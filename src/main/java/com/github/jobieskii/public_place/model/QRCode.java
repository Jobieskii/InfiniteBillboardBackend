package com.github.jobieskii.public_place.model;

import jakarta.persistence.*;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;


@Getter
@Entity
@Table(name = "qrcodes")
public class QRCode {
    @Value("${ORIGIN}")
    private static String origin;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private long x;

    private long y;

    private long xr;

    private long yr;

    private String url;

    public QRCode(long x, long y, int width, int height, String url) {
        this.x = x;
        this.y = y;
        this.xr = x + width;
        this.yr = y + height;
        this.url = prepURL(url);
    }

    private static String prepURL(String url) {
        if (origin != null && url.startsWith(origin)) {
            return "<a class=\"inside\" href=\""+url+"\"></a>"; //TODO: code injection any1?
        } else {
            return "<a class=\"outside\" href=\""+url+"\" target=\"_blank\"></a>";
        }
    }

    public QRCode() {
        this.id = 0L;
        this.x = 0;
        this.y = 0;
        this.xr = 0;
        this.yr = 0;
    }
}
