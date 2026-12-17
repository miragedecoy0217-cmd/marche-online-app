package com.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.marche.model.Address;
import com.marche.util.DBConnection;

public class AddressDAO {

	/** ログイン中のユーザーの配送先（既定の住所が先頭） */
	public List<Address> findByUserId(int userId) throws SQLException {
		String sql = "SELECT * FROM shipping_address WHERE user_id = ? "
				+ "ORDER BY is_default DESC, address_id";
		List<Address> list = new ArrayList<>();

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, userId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Address a = new Address();
					a.setAddressId(rs.getInt("address_id"));
					a.setUserId(rs.getInt("user_id"));
					a.setLabel(rs.getString("label"));
					a.setRecipient(rs.getString("recipient"));
					a.setPostalCode(rs.getString("postal_code"));
					a.setPrefecture(rs.getString("prefecture"));
					a.setAddressLine(rs.getString("address_line"));
					a.setDefaultAddress(rs.getBoolean("is_default"));
					list.add(a);
				}
			}
		}
		return list;
	}

	/** 追加。既定にする場合は、ほかの住所の既定を外してから登録する */
	public void insert(Address a) throws SQLException {
		String reset = "UPDATE shipping_address SET is_default = false WHERE user_id = ?";
		String sql = "INSERT INTO shipping_address "
				+ "(user_id, label, recipient, postal_code, prefecture, address_line, is_default) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?)";

		try (Connection con = DBConnection.getConnection()) {
			con.setAutoCommit(false);
			try {
				if (a.isDefaultAddress()) {
					try (PreparedStatement ps = con.prepareStatement(reset)) {
						ps.setInt(1, a.getUserId());
						ps.executeUpdate();
					}
				}
				try (PreparedStatement ps = con.prepareStatement(sql)) {
					ps.setInt(1, a.getUserId());
					ps.setString(2, a.getLabel());
					ps.setString(3, a.getRecipient());
					ps.setString(4, a.getPostalCode());
					ps.setString(5, a.getPrefecture());
					ps.setString(6, a.getAddressLine());
					ps.setBoolean(7, a.isDefaultAddress());
					ps.executeUpdate();
				}
				con.commit();
			} catch (SQLException e) {
				con.rollback();
				throw e;
			} finally {
				con.setAutoCommit(true);
			}
		}
	}
}
