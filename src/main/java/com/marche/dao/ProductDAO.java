package com.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.marche.model.Product;
import com.marche.util.DBConnection;

/**
 * productsテーブルに対するデータアクセスクラス。
 * すべてのSQL実行にPreparedStatementを使用する（SQLインジェクション対策）。
 */
public class ProductDAO {

    /** SELECTするカラム（mapRowと順序・名前を揃える） */
    private static final String COLUMNS =
            "product_id, category_id, product_name, description, price, "
            + "stock_count, image_path, created_at, updated_at, is_deleted";

    // =====================================================================
    // 既存メソッド（そのまま）
    // =====================================================================

    /**
     * 論理削除されていない商品を全件取得する。
     */
    public List<Product> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM products WHERE is_deleted = false ORDER BY product_id";

        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * product_idを条件に1件取得する（削除済みも含む）。見つからない場合はnullを返す。
     * 管理画面の編集などで使う。客側の詳細画面では findActiveById を使うこと。
     */
    public Product findById(int productId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM products WHERE product_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    /**
     * category_idを条件に商品を絞り込む（論理削除されたものは除く）。
     */
    public List<Product> findByCategory(int categoryId) throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM products WHERE category_id = ? AND is_deleted = false "
                + "ORDER BY product_id";

        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, categoryId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * product_name / descriptionに対してキーワードの部分一致検索を行う。
     */
    public List<Product> searchByKeyword(String keyword) throws SQLException {
        return search(keyword, null, 1, Integer.MAX_VALUE);
    }

    // =====================================================================
    // 追加：客側（No.6 商品一覧 / No.7 商品詳細）
    // =====================================================================

    /**
     * 商品一覧用：キーワード・カテゴリを組み合わせて絞り込み、ページ単位で取得する。
     *
     * @param keyword    キーワード（null・空文字なら条件に使わない）
     * @param categoryId カテゴリID（nullなら条件に使わない）
     * @param page       ページ番号（1始まり。1未満は1として扱う）
     * @param pageSize   1ページの件数
     */
    public List<Product> search(String keyword, Integer categoryId, int page, int pageSize)
            throws SQLException {

        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS
                + " FROM products WHERE is_deleted = false");
        List<Object> params = new ArrayList<>();
        appendSearchConditions(sql, params, keyword, categoryId);
        sql.append(" ORDER BY product_id LIMIT ? OFFSET ?");

        int safePage = Math.max(page, 1);
        long offset = (long) (safePage - 1) * pageSize;
        params.add(pageSize);
        params.add(offset);

        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            bind(pstmt, params);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * 商品一覧用：search() と同じ条件での総件数（総ページ数の計算に使う）。
     */
    public int countSearch(String keyword, Integer categoryId) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM products WHERE is_deleted = false");
        List<Object> params = new ArrayList<>();
        appendSearchConditions(sql, params, keyword, categoryId);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            bind(pstmt, params);

            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * 客側の商品詳細用：論理削除されていない商品のみ取得する。
     * 見つからない（または削除済み）場合はnullを返す。
     */
    public Product findActiveById(int productId) throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM products WHERE product_id = ? AND is_deleted = false";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);

            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    // =====================================================================
    // 追加：管理側（No.19〜24 商品管理）
    // =====================================================================

    /**
     * 管理用の商品一覧（論理削除されていないもの）をページ単位で取得する。
     */
    public List<Product> findAllForAdmin(int page, int pageSize) throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM products WHERE is_deleted = false "
                + "ORDER BY product_id LIMIT ? OFFSET ?";

        int safePage = Math.max(page, 1);
        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pageSize);
            pstmt.setLong(2, (long) (safePage - 1) * pageSize);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * 管理用一覧の総件数（論理削除されていないもの）。
     */
    public int countForAdmin() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE is_deleted = false";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        }
    }

    // =====================================================================
    // 追加：管理側（No.29 在庫管理）検索・絞り込み・並び替え
    // =====================================================================

    /**
     * 在庫管理用：条件で絞り込んだ商品をページ単位で取得する。
     *
     * @param keyword    商品名の一部、または商品ID（null・空文字なら条件に使わない）
     * @param categoryId カテゴリID（nullなら条件に使わない）
     * @param filter     "alert" = 在庫が lowStock 以下（売り切れ含む）、"out" = 売り切れのみ、それ以外 = すべて
     * @param sort       "stock" = 在庫が少ない順、それ以外 = ID順
     * @param lowStock   「残りわずか」とみなす在庫数
     */
    public List<Product> searchForStock(String keyword, Integer categoryId, String filter,
                                        String sort, int lowStock, int page, int pageSize)
            throws SQLException {

        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS
                + " FROM products WHERE is_deleted = false");
        List<Object> params = new ArrayList<>();
        appendStockConditions(sql, params, keyword, categoryId, filter, lowStock);

        // 並び順は決まった2種類からだけ選ぶ（画面から来た文字をSQLに入れない）
        if ("stock".equals(sort)) {
            sql.append(" ORDER BY stock_count ASC, product_id");
        } else {
            sql.append(" ORDER BY product_id");
        }
        sql.append(" LIMIT ? OFFSET ?");

        int safePage = Math.max(page, 1);
        params.add(pageSize);
        params.add((long) (safePage - 1) * pageSize);

        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            bind(pstmt, params);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * 在庫管理用：searchForStock() と同じ条件での総件数。
     */
    public int countForStock(String keyword, Integer categoryId, String filter, int lowStock)
            throws SQLException {

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM products WHERE is_deleted = false");
        List<Object> params = new ArrayList<>();
        appendStockConditions(sql, params, keyword, categoryId, filter, lowStock);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            bind(pstmt, params);

            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * 在庫管理用：売り切れ・残りわずかの件数（検索条件に関係なく全商品で数える）。
     *
     * @return [0] = 売り切れの件数、[1] = 残りわずか（1〜lowStock個）の件数
     */
    public int[] countStockAlerts(int lowStock) throws SQLException {
        String sql = "SELECT "
                + "COUNT(*) FILTER (WHERE stock_count <= 0) AS out_count, "
                + "COUNT(*) FILTER (WHERE stock_count BETWEEN 1 AND ?) AS low_count "
                + "FROM products WHERE is_deleted = false";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, lowStock);

            try (ResultSet rs = pstmt.executeQuery()) {
                rs.next();
                return new int[] { rs.getInt("out_count"), rs.getInt("low_count") };
            }
        }
    }

    // =====================================================================

    /**
     * トップページ用：新着商品（登録が新しい順）を取得する。
     *
     * @param limit 取得する件数
     */
    public List<Product> findNewArrivals(int limit) throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM products WHERE is_deleted = false "
                + "ORDER BY created_at DESC, product_id DESC LIMIT ?";

        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * 商品を新規登録する。
     * imagePath が null の場合は画像なしとして登録する。
     */
    public void insert(Product p) throws SQLException {
        String sql = "INSERT INTO products "
                + "(category_id, product_name, description, price, stock_count, "
                + "image_path, created_at, updated_at, is_deleted) "
                + "VALUES (?, ?, ?, ?, ?, ?, now(), now(), false)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, p.getCategoryId());
            pstmt.setString(2, p.getProductName());
            pstmt.setString(3, p.getDescription());
            pstmt.setBigDecimal(4, p.getPrice());
            pstmt.setInt(5, p.getStockCount());
            pstmt.setString(6, p.getImagePath());

            pstmt.executeUpdate();
        }
    }

    /**
     * 商品情報を更新する（updated_atも同時更新）。
     * imagePath が null の場合は既存の画像パスを維持する（No.23の仕様）。
     * 更新できた場合はtrue、対象が存在しない（または削除済み）場合はfalse。
     */
    public boolean update(Product p) throws SQLException {
        String sql = "UPDATE products SET category_id = ?, product_name = ?, description = ?, "
                + "price = ?, stock_count = ?, image_path = COALESCE(?, image_path), "
                + "updated_at = now() "
                + "WHERE product_id = ? AND is_deleted = false";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, p.getCategoryId());
            pstmt.setString(2, p.getProductName());
            pstmt.setString(3, p.getDescription());
            pstmt.setBigDecimal(4, p.getPrice());
            pstmt.setInt(5, p.getStockCount());
            pstmt.setString(6, p.getImagePath());
            pstmt.setInt(7, p.getProductId());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * 論理削除（is_deleted = true）。物理削除は行わない（注文履歴の参照を保持するため）。
     * 更新できた場合はtrue、対象が存在しない（または削除済み）場合はfalse。
     */
    public boolean logicalDelete(int productId) throws SQLException {
        String sql = "UPDATE products SET is_deleted = true, updated_at = now() "
                + "WHERE product_id = ? AND is_deleted = false";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, productId);
            return pstmt.executeUpdate() > 0;
        }
    }

    // =====================================================================
    // 内部ヘルパー
    // =====================================================================

    /**
     * 検索条件（キーワード・カテゴリ）をSQLとパラメータ一覧に追加する。
     * 値はSQLに連結せず、必ず ? でバインドする。
     */
    private void appendSearchConditions(StringBuilder sql, List<Object> params,
                                        String keyword, Integer categoryId) {
        if (categoryId != null) {
            sql.append(" AND category_id = ?");
            params.add(categoryId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (product_name ILIKE ? ESCAPE '\\' OR description ILIKE ? ESCAPE '\\')");
            String pattern = "%" + escapeLike(keyword.trim()) + "%";
            params.add(pattern);
            params.add(pattern);
        }
    }

    /**
     * 在庫管理用の検索条件をSQLとパラメータ一覧に追加する。
     * キーワードは商品名の部分一致。数字だけのときは商品IDの一致でも探す。
     */
    private void appendStockConditions(StringBuilder sql, List<Object> params,
                                       String keyword, Integer categoryId,
                                       String filter, int lowStock) {
        if (categoryId != null) {
            sql.append(" AND category_id = ?");
            params.add(categoryId);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            String k = keyword.trim();
            String pattern = "%" + escapeLike(k) + "%";
            if (k.matches("\\d{1,9}")) {
                sql.append(" AND (product_name ILIKE ? ESCAPE '\\' OR product_id = ?)");
                params.add(pattern);
                params.add(Integer.valueOf(k));
            } else {
                sql.append(" AND product_name ILIKE ? ESCAPE '\\'");
                params.add(pattern);
            }
        }
        if ("alert".equals(filter)) {
            sql.append(" AND stock_count <= ?");
            params.add(lowStock);
        } else if ("out".equals(filter)) {
            sql.append(" AND stock_count <= 0");
        }
    }

    /**
     * LIKEの特殊文字（% _ \）を文字そのものとして検索するためにエスケープする。
     */
    private String escapeLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /**
     * パラメータ一覧を順番にPreparedStatementへ設定する。
     */
    private void bind(PreparedStatement pstmt, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object v = params.get(i);
            int idx = i + 1;
            if (v instanceof Integer) {
                pstmt.setInt(idx, (Integer) v);
            } else if (v instanceof Long) {
                pstmt.setLong(idx, (Long) v);
            } else {
                pstmt.setString(idx, (String) v);
            }
        }
    }

    /**
     * ResultSetの1行をProductオブジェクトに変換する。
     */
    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setProductName(rs.getString("product_name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setStockCount(rs.getInt("stock_count"));
        p.setImagePath(rs.getString("image_path"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            p.setCreatedAt(createdAt.toLocalDateTime());
        }
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            p.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        p.setDeleted(rs.getBoolean("is_deleted"));
        return p;
    }
}
