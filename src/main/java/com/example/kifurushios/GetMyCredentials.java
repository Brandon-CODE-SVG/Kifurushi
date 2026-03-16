//package com.example.kifurushios;
//
//import org.bouncycastle.jce.provider.BouncyCastleProvider;
//import org.springframework.core.io.ClassPathResource;
//
//import javax.crypto.Cipher;
//import java.io.InputStream;
//import java.security.Security;
//import java.security.cert.CertificateFactory;
//import java.security.cert.X509Certificate;
//import java.util.Base64;
//
//public class GetMyCredentials {
//    public static void main(String[] args) {
//        try {
//            // 1. Add Security Provider
//            Security.addProvider(new BouncyCastleProvider());
//
//            // 2. Load the cert.cer you just created
//            InputStream in = new ClassPathResource("cert.cer").getInputStream();
//            CertificateFactory factory = CertificateFactory.getInstance("X.509");
//            X509Certificate certificate = (X509Certificate) factory.generateCertificate(in);
//
//            // 3. Encrypt the Sandbox Password
//            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
//            cipher.init(Cipher.ENCRYPT_MODE, certificate.getPublicKey());
//
//            String passwordToEncrypt = "Safaricom999!"; // Default Sandbox Password
//            byte[] encryptedBytes = cipher.doFinal(passwordToEncrypt.getBytes());
//
//            // 4. Print the Result
//            String result = Base64.getEncoder().encodeToString(encryptedBytes);
//            System.out.println("\n✅ SUCCESS! HERE IS YOUR CREDENTIAL:\n");
//            System.out.println("mpesa.security.credential=" + result);
//            System.out.println("\n(Copy the line above into application.properties)");
//
//        } catch (Exception e) {
//            System.out.println("❌ ERROR: " + e.getMessage());
//            System.out.println("Make sure you pasted the text into src/main/resources/cert.cer");
//            e.printStackTrace();
//        }
//    }
//}