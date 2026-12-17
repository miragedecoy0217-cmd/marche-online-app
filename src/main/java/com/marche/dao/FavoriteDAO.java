package com.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.marche.util.DBConnection;

public class FavoriteDAO {

	/** お気に入りの商品一覧（削除された商品は除く） */
	public List<Map<String, Object>> findByUserId(int userId) throws SQLException {
		String sql = "SELECT p.product_id, p.product_name, p.price, p.image_path "
				+ "FROM favorite f JOIN products p ON f.product_id = p.product_id "
				+ "WHERE f.user_id = ? AND p.is_deleted = false ORDER BY f.created_at DESC";
		List<Map<String, Object>> list = new ArrayList<>();

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, userId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Map<String, Object> item = new HashMap<>();
					item.put("productId", rs.getInt("product_id"));
					item.put("productName", rs.getString("product_name"));
					item.put("price", rs.getBigDecimal("price"));
					item.put("imagePath", rs.getString("image_path"));
					list.add(item);
				}
			}
		}
		return list;
	}

	/** 追加（登録済みなら何もしない） */
	public void add(int userId, int productId) throws SQLException {
		execute("INSERT INTO favorite (user_id, product_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
				userId, productId);
	}

	public void remove(int userId, int productId) throws SQLException {
		execute("DELETE FROM favorite WHERE user_id = ? AND product_id = ?", userId, productId);
	}

	private void execute(String sql, int userId, int productId) throws SQLException {
		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, userId);
			ps.setInt(2, productId);
			ps.executeUpdate();
		}
	}
}
