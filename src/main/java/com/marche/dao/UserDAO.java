package com.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.marche.model.User;
import com.marche.util.DBConnection;

public class UserDAO {

	public User findByEmail(String email) throws SQLException {

		String sql = "SELECT * FROM users WHERE email = ?";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, email);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					User user = new User();
					user.setUser_id(rs.getInt("user_id"));
					user.setEmail(rs.getString("email"));
					user.setPassword_hash(rs.getString("password_hash"));
					user.setName(rs.getString("name"));

					return user;
				}
			}
		}

		return null;
	}

	// ユーザーを新規登録するメソッド
	public void insert(User user) throws SQLException {
		String sql = "INSERT INTO users (email, password_hash, name) VALUES (?, ?, ?)";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, user.getEmail());
			pstmt.setString(2, user.getPassword_hash());
			pstmt.setString(3, user.getName());

			pstmt.executeUpdate();
		}
	}

	// 名前とメールアドレスを更新するメソッド
	public void updateProfile(int userId, String name, String email) throws SQLException {
		String sql = "UPDATE users SET name = ?, email = ? WHERE user_id = ?";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, name);
			pstmt.setString(2, email);
			pstmt.setInt(3, userId);
			pstmt.executeUpdate();
		}
	}
}