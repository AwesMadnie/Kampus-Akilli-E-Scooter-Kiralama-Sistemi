package com.kampus.scooter.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Araclar icin PNG formatinda QR kod gorseli ureten servis.
 */
@Service
public class QrKodService {

    public byte[] qrPngUret(String icerik, int boyut) {
        QRCodeWriter writer = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = Map.of(
                EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name(),
                EncodeHintType.MARGIN, 1
        );
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            BitMatrix matrix = writer.encode(icerik, BarcodeFormat.QR_CODE, boyut, boyut, hints);
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (WriterException | IOException ex) {
            throw new IllegalStateException("QR kod oluşturulamadı: " + ex.getMessage(), ex);
        }
    }
}
