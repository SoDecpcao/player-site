package com.example.loveplayer.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Track {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;       // Título (opcional; tenta inferir do link no futuro)
    private String artist;      // Artista (opcional)
    private String source;      // "SPOTIFY" | "YOUTUBE" | "MP3"
    @Column(length = 2000)
    private String originalUrl; // link inserido (ou "uploads/xxx.mp3")
    @Column(length = 2000)
    private String embedUrl;    // url de embed (iframe) ou do mp3
    @Column(length = 2000)
    private String coverUrl;    // capa (youtube thumb, capa spotify se informado)
    private LocalDateTime createdAt = LocalDateTime.now();

    // getters/setters
    public Long getId(){return id;}
    public String getTitle(){return title;}
    public void setTitle(String t){this.title=t;}
    public String getArtist(){return artist;}
    public void setArtist(String a){this.artist=a;}
    public String getSource(){return source;}
    public void setSource(String s){this.source=s;}
    public String getOriginalUrl(){return originalUrl;}
    public void setOriginalUrl(String u){this.originalUrl=u;}
    public String getEmbedUrl(){return embedUrl;}
    public void setEmbedUrl(String u){this.embedUrl=u;}
    public String getCoverUrl(){return coverUrl;}
    public void setCoverUrl(String c){this.coverUrl=c;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public void setCreatedAt(LocalDateTime t){this.createdAt=t;}
}
