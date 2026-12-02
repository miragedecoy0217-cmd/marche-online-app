package com.marche.util;

import java.util.Properties;

import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class MailUtil {

    // 使うメールサーバー（SMTP）に合わせて書き換えてください
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String FROM_EMAIL = "your-email@example.com";
    private static final String USERNAME = "your-email@example.com";
    private static final String PASSWORD = "your-app-password";

    public static void sendOrderConfirmation(String toEmail, String userName, int orderId, int totalAmount)
            throws MessagingException {

        Properties props = new Properties();
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(USERNAME, PASSWORD);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(FROM_EMAIL));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject("【Marche Online】ご注文ありがとうございます（注文番号: #" + orderId + "）", "UTF-8");

        String displayName = (userName != null && !userName.isEmpty()) ? userName + " 様" : "お客様";
        StringBuilder body = new StringBuilder();
        body.append(displayName).append("\n\n");
        body.append("Marche Onlineをご利用いただきありがとうございます。\n");
        body.append("以下の内容でご注文を受け付けました。\n\n");
        body.append("・注文番号: #").append(orderId).append("\n");
        body.append("・合計金額: ¥").append(totalAmount).append("\n\n");
        body.append("商品発送まで今しばらくお待ちください。\n");

        message.setText(body.toString(), "UTF-8");
        Transport.send(message);
    }
}