package com.example.loveplayer.web;

import com.example.loveplayer.model.Track;
import com.example.loveplayer.repo.TrackRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final TrackRepository repo;
    @Value("${app.upload.dir}") private String uploadDir;

    public ApiController(TrackRepository repo){ this.repo = repo; }

    // --------- REST ---------
    @GetMapping("/tracks")
    public List<Track> tracks(){ return repo.findAll(); }

    @PostMapping("/tracks")
    public Track addByLink(@RequestBody Map<String,String> body){
        String url = body.getOrDefault("url","").trim();
        String title = body.getOrDefault("title","");
        String artist = body.getOrDefault("artist","");
        if (url.isEmpty()) throw new RuntimeException("URL vazia");

        Track t = new Track();
        t.setOriginalUrl(url);
        t.setTitle(title);
        t.setArtist(artist);

        if (isSpotify(url)) {
            t.setSource("SPOTIFY");
            String idAndType = toSpotifyEmbed(url); // ex: track/XXXXXXXXXXXX
            t.setEmbedUrl("https://open.spotify.com/embed/" + idAndType + "?theme=0");

            // ★ pega a capa oficial via oEmbed; se falhar, usa fallback
            String cover = fetchSpotifyCover(url);
            t.setCoverUrl(cover != null ? cover : "/img/spotify-cover.png");

        } else if (isYouTube(url)) {
            t.setSource("YOUTUBE");
            String vid = youtubeId(url);
            t.setEmbedUrl("https://www.youtube.com/embed/" + vid);
            t.setCoverUrl("https://img.youtube.com/vi/" + vid + "/hqdefault.jpg");
        } else {
            throw new RuntimeException("Formato não reconhecido (use links do Spotify/YouTube ou faça upload de MP3).");
        }

        return repo.save(t);
    }

    @PostMapping(value="/upload", consumes= MediaType.MULTIPART_FORM_DATA_VALUE)
    public Track upload(@RequestPart("file") MultipartFile file,
                        @RequestPart(value="title", required=false) String title,
                        @RequestPart(value="artist", required=false) String artist) throws Exception {
        if (file.isEmpty()) throw new Exception("Arquivo vazio");

        String ext = StringUtils.getFilenameExtension(file.getOriginalFilename());
        if (ext == null) ext = "mp3";
        String name = UUID.randomUUID() + "." + ext.toLowerCase();

        Path root = Path.of(uploadDir);
        Files.createDirectories(root);
        Path target = root.resolve(name);
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }

        Track t = new Track();
        t.setSource("MP3");
        t.setOriginalUrl("/uploads/" + name);
        t.setEmbedUrl("/uploads/" + name);
        t.setTitle(title != null ? title : file.getOriginalFilename());
        t.setArtist(artist);
        t.setCoverUrl("/img/mp3-cover.png");
        return repo.save(t);
    }

    @DeleteMapping("/tracks/{id}")
    public void del(@PathVariable Long id){ repo.deleteById(id); }

    // --------- Helpers ---------
    private boolean isSpotify(String u){ return u.contains("open.spotify.com"); }
    private boolean isYouTube(String u){ return u.contains("youtube.com") || u.contains("youtu.be"); }

    // aceita open.spotify.com/track|album|playlist/... com variações (intl-pt, embed, user/.., etc.)
    private String toSpotifyEmbed(String url) {
        String u = url.trim()
                .replaceFirst("^https?://", "")
                .replaceFirst("^www\\.", "");
        u = u.split("\\?")[0];

        Pattern p = Pattern.compile(
                "spotify\\.com/(?:embed/|intl-[a-z]{2}/|user/[^/]+/)?(track|album|playlist)/([A-Za-z0-9]{22})",
                Pattern.CASE_INSENSITIVE
        );
        Matcher m = p.matcher(u);
        if (m.find()) return m.group(1).toLowerCase() + "/" + m.group(2);
        throw new RuntimeException("Link do Spotify inválido — use links de música, álbum ou playlist.");
    }

    // oEmbed público do Spotify — retorna thumbnail_url sem precisar de OAuth
    private String fetchSpotifyCover(String originalUrl) {
        try {
            String oembedUrl = "https://open.spotify.com/oembed?url=" +
                    URLEncoder.encode(originalUrl, StandardCharsets.UTF_8);
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder(URI.create(oembedUrl)).GET().build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                ObjectMapper om = new ObjectMapper();
                JsonNode json = om.readTree(resp.body());
                String thumb = json.path("thumbnail_url").asText(null);
                return (thumb != null && !thumb.isBlank()) ? thumb : null;
            }
        } catch (Exception ignored) {}
        return null;
    }

    private String youtubeId(String url){
        Matcher m1 = Pattern.compile("youtu\\.be/([\\w-]{11})").matcher(url);
        if (m1.find()) return m1.group(1);
        Matcher m2 = Pattern.compile("[?&]v=([\\w-]{11})").matcher(url);
        if (m2.find()) return m2.group(1);
        throw new RuntimeException("Link do YouTube inválido");
    }
}
