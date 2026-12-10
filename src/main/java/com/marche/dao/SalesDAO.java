package com.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.marche.model.SalesData;
import com.marche.util.DBConnection;

/**
 * 売上集計用のデータアクセスクラス（参照のみ）。
 * 集計の対象は、キャンセル(cancelled)・返金(refunded)以外の注文。
 * ビュー(v_sales_by_product)は使わず、orders との JOIN で集計する。
 *
 * 期間つきのメソッドは from〜to（両端の日を含む）で集計する。
 * from / to に null を渡すと、その側は制限なしになる。
 */
public class SalesDAO {

    // ================= 期間指定なし（今までどおり。CSV出力などから使える） =================

    public List<SalesData> findDaily() throws SQLException {
        return findDaily(null, null);
    }

    public List<SalesData> findMonthly() throws SQLException {
        return findMonthly(null, null);
    }

    public List<SalesData> findByCategory() throws SQLException {
        return findByCategory(null, null);
    }

    public List<SalesData> findByProduct() throws SQLException {
        return findByProduct(null, null);
    }

    public SalesData findTotal() throws SQLException {
        return findTotal(null, null);
    }

    // ================= 期間指定あり =================

    /** 日次売上（日付の古い順）。label は "yyyy-MM-dd"。 */
    public List<SalesData> findDaily(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT CAST(order_at AS DATE) AS label, "
                + "COUNT(*) AS order_count, SUM(total_amount) AS total_sales "
                + "FROM orders "
                + "WHERE status NOT IN ('cancelled', 'refunded') "
                + period("order_at", from, to)
                + "GROUP BY CAST(order_at AS DATE) "
                + "ORDER BY label";
        return query(sql, false, from, to);
    }

    /** 月次売上（月の古い順）。label は "yyyy-MM"。 */
    public List<SalesData> findMonthly(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT TO_CHAR(order_at, 'YYYY-MM') AS label, "
                + "COUNT(*) AS order_count, SUM(total_amount) AS total_sales "
                + "FROM orders "
                + "WHERE status NOT IN ('cancelled', 'refunded') "
                + period("order_at", from, to)
                + "GROUP BY TO_CHAR(order_at, 'YYYY-MM') "
                + "ORDER BY label";
        return query(sql, false, from, to);
    }

    /** カテゴリ別売上（売上の多い順）。label はカテゴリ名。 */
    public List<SalesData> findByCategory(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT c.category_name AS label, "
                + "COUNT(DISTINCT d.order_id) AS order_count, "
                + "SUM(d.quantity) AS total_qty, "
                + "SUM(d.quantity * d.unit_price) AS total_sales "
                + "FROM order_details d "
                + "JOIN orders o ON d.order_id = o.order_id "
                + "AND o.status NOT IN ('cancelled', 'refunded') "
                + period("o.order_at", from, to)
                + "JOIN products p ON d.product_id = p.product_id "
                + "JOIN categories c ON p.category_id = c.category_id "
                + "GROUP BY c.category_id, c.category_name "
                + "ORDER BY total_sales DESC";
        return query(sql, true, from, to);
    }

    /** 商品別売上（売上の多い順、売上のない商品は含まない）。label は商品名。 */
    public List<SalesData> findByProduct(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT p.product_name AS label, "
                + "COUNT(DISTINCT d.order_id) AS order_count, "
                + "SUM(d.quantity) AS total_qty, "
                + "SUM(d.quantity * d.unit_price) AS total_sales "
                + "FROM order_details d "
                + "JOIN orders o ON d.order_id = o.order_id "
                + "AND o.status NOT IN ('cancelled', 'refunded') "
                + period("o.order_at", from, to)
                + "JOIN products p ON d.product_id = p.product_id "
                + "GROUP BY p.product_id, p.product_name "
                + "ORDER BY total_sales DESC";
        return query(sql, true, from, to);
    }

    /**
     * 期間の売上合計と注文件数（サマリカード用）。
     * 昨日だけなら findTotal(昨日, 昨日) のように同じ日を渡す。
     * 注文が1件もなくても、売上0・件数0の SalesData を返す。
     */
    public SalesData findTotal(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT COUNT(*) AS order_count, "
                + "COALESCE(SUM(total_amount), 0) AS total_sales "
                + "FROM orders "
                + "WHERE status NOT IN ('cancelled', 'refunded') "
                + period("order_at", from, to);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            bindPeriod(ps, from, to);

            try (ResultSet rs = ps.executeQuery()) {
                SalesData s = new SalesData();
                s.setLabel("合計");
                if (rs.next()) {
                    s.setOrderCount(rs.getLong("order_count"));
                    s.setTotalSales(rs.getBigDecimal("total_sales"));
                }
                return s;
            }
        }
    }

    // ------------------------------------------------------------

    /**
     * 期間の条件をSQLの文字列にする。
     * to は「翌日0時より前」にして、終了日の当日分（時刻つき）も含める。
     */
    private String period(String column, LocalDate from, LocalDate to) {
        StringBuilder sb = new StringBuilder();
        if (from != null) {
            sb.append("AND ").append(column).append(" >= ? ");
        }
        if (to != null) {
            sb.append("AND ").append(column).append(" < ? ");
        }
        return sb.toString();
    }

    /** period() で作った ? に、日付の値を入れる。 */
    private void bindPeriod(PreparedStatement ps, LocalDate from, LocalDate to) throws SQLException {
        int i = 1;
        if (from != null) {
            ps.setTimestamp(i++, Timestamp.valueOf(from.atStartOfDay()));
        }
        if (to != null) {
            ps.setTimestamp(i++, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
        }
    }

    /**
     * SQLを実行して SalesData のリストにする共通処理。
     * withQty が true のとき、total_qty 列も読む。
     */
    private List<SalesData> query(String sql, boolean withQty,
                                  LocalDate from, LocalDate to) throws SQLException {
        List<SalesData> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            bindPeriod(ps, from, to);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SalesData s = new SalesData();
                    s.setLabel(rs.getString("label"));
                    s.setOrderCount(rs.getLong("order_count"));
                    s.setTotalSales(rs.getBigDecimal("total_sales"));
                    if (withQty) {
                        s.setTotalQty(rs.getLong("total_qty"));
                    }
                    list.add(s);
                }
            }
        }
        return list;
    }
}