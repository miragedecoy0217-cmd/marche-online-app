package com.marche.model;

import java.io.Serializable;

/**
 * 在庫CSV取り込みの1行分（確認画面の表示と、反映のときに使う）。
 * 確認から反映までの間はセッションに入れておくので Serializable にする。
 */
public class StockImportRow implements Serializable {

    private static final long serialVersionUID = 1L;

    /** CSVの何行目か（エラーの場所を伝えるため） */
    private int lineNo;
    private int productId;
    private String productName;
    /** 確認した時点の在庫数 */
    private int currentStock;
    /** CSVに書かれていた新しい在庫数 */
    private int newStock;
    /** エラーの内容（問題がなければ null） */
    private String error;

    /** 増減数（新しい在庫 − 今の在庫） */
    public int getDiff() {
        return newStock - currentStock;
    }

    /** エラーがある行か */
    public boolean isInvalid() {
        return error != null;
    }

    /** 在庫が変わる行か（エラーの行は false） */
    public boolean isChanged() {
        return error == null && newStock != currentStock;
    }

    public int getLineNo() { return lineNo; }
    public void setLineNo(int lineNo) { this.lineNo = lineNo; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getCurrentStock() { return currentStock; }
    public void setCurrentStock(int currentStock) { this.currentStock = currentStock; }

    public int getNewStock() { return newStock; }
    public void setNewStock(int newStock) { this.newStock = newStock; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}
