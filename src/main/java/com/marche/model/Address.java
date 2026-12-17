package com.marche.model;

public class Address {
	private int addressId;
	private int userId;
	private String label;
	private String recipient;
	private String postalCode;
	private String prefecture;
	private String addressLine;
	private boolean defaultAddress;

	public int getAddressId() { return addressId; }
	public void setAddressId(int addressId) { this.addressId = addressId; }
	public int getUserId() { return userId; }
	public void setUserId(int userId) { this.userId = userId; }
	public String getLabel() { return label; }
	public void setLabel(String label) { this.label = label; }
	public String getRecipient() { return recipient; }
	public void setRecipient(String recipient) { this.recipient = recipient; }
	public String getPostalCode() { return postalCode; }
	public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
	public String getPrefecture() { return prefecture; }
	public void setPrefecture(String prefecture) { this.prefecture = prefecture; }
	public String getAddressLine() { return addressLine; }
	public void setAddressLine(String addressLine) { this.addressLine = addressLine; }
	public boolean isDefaultAddress() { return defaultAddress; }
	public void setDefaultAddress(boolean defaultAddress) { this.defaultAddress = defaultAddress; }
}
