package service;

import api.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import model.Buku;
import model.BukuSearchResult;

public class BukuService {
    private static final int MAX_PAGE_SIZE = 500;
    private final ApiClient apiClient;

    public BukuService() {
        this(new ApiClient());
    }

    public BukuService(ApiClient apiClient) {
        this.apiClient = Objects.requireNonNull(apiClient, "ApiClient tidak boleh null.");
    }

    public BukuSearchResult cariBukuPage(String keyword, Integer idKategori, int page, int pageSize) throws Exception {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(pageSize, MAX_PAGE_SIZE));

        StringBuilder path = new StringBuilder("/buku?page=")
                .append(safePage)
                .append("&limit=")
                .append(safeSize);

        if (keyword != null && !keyword.trim().isEmpty()) {
            path.append("&keyword=").append(ApiClient.encode(keyword.trim()));
        }
        if (idKategori != null && idKategori > 0) {
            path.append("&id_kategori=").append(idKategori);
        }

        JsonObject res = apiClient.get(path.toString());
        ensureSuccess(res);

        JsonElement dataEl = res.get("data");
        List<Buku> daftar = new ArrayList<>();
        boolean hasMore = false;
        int respPage = safePage;
        int respLimit = safeSize;

        if (dataEl != null && dataEl.isJsonObject()) {
            JsonObject dataObj = dataEl.getAsJsonObject();
            JsonArray items = dataObj.has("items") && dataObj.get("items").isJsonArray()
                    ? dataObj.getAsJsonArray("items")
                    : new JsonArray();
            for (JsonElement el : items) {
                if (el.isJsonObject()) {
                    daftar.add(mapBuku(el.getAsJsonObject()));
                }
            }
            if (dataObj.has("has_more") && !dataObj.get("has_more").isJsonNull()) {
                hasMore = dataObj.get("has_more").getAsBoolean();
            } else {
                hasMore = daftar.size() >= safeSize;
            }
            if (dataObj.has("page") && !dataObj.get("page").isJsonNull()) {
                respPage = dataObj.get("page").getAsInt();
            }
            if (dataObj.has("limit") && !dataObj.get("limit").isJsonNull()) {
                respLimit = dataObj.get("limit").getAsInt();
            }
        } else if (dataEl != null && dataEl.isJsonArray()) {
            for (JsonElement el : dataEl.getAsJsonArray()) {
                if (el.isJsonObject()) {
                    daftar.add(mapBuku(el.getAsJsonObject()));
                }
            }
            hasMore = daftar.size() >= safeSize;
        }

        return new BukuSearchResult(daftar, respPage, respLimit, hasMore);
    }

    public List<Buku> cariBuku(String keyword, Integer idKategori, int page, int pageSize) throws Exception {
        return cariBukuPage(keyword, idKategori, page, pageSize).getItems();
    }

    public Buku tambahBuku(Buku b) throws Exception {
        validasiBuku(b);
        JsonObject res = apiClient.post("/buku", toPayload(b));
        ensureSuccess(res);
        return extractBukuOrDefault(res, b);
    }

    public Buku ubahBuku(Buku b) throws Exception {
        if (b == null || b.getId() <= 0) {
            throw new IllegalArgumentException("ID buku tidak valid.");
        }
        validasiBuku(b);
        JsonObject res = apiClient.put("/buku/" + b.getId(), toPayload(b));
        ensureSuccess(res);
        return extractBukuOrDefault(res, b);
    }

    public boolean hapusBuku(long id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("ID buku tidak valid.");
        }
        JsonObject res = apiClient.delete("/buku/" + id);
        ensureSuccess(res);
        return true;
    }

    public static Buku mapBuku(JsonObject obj) {
        long id = getLong(obj, "id", 0L);
        int idKategori = getInt(obj, "id_kategori", getInt(obj, "idKategori", 0));
        String isbn = getString(obj, "isbn", "");
        String judul = getString(obj, "judul", "");
        String penulis = getString(obj, "penulis", "");
        String penerbit = getString(obj, "penerbit", "");
        int tahunTerbit = getInt(obj, "tahun_terbit", getInt(obj, "tahunTerbit", 0));
        int stok = getInt(obj, "stok", 0);
        boolean aktif = getBoolean(obj, "active", getBoolean(obj, "aktif", true));

        Buku buku = new Buku(id, idKategori, isbn, judul, penulis, penerbit, tahunTerbit, stok, aktif);
        String namaKategori = getNullableString(obj, "nama_kategori");
        if (namaKategori == null) {
            namaKategori = getNullableString(obj, "namaKategori");
        }
        buku.setNamaKategori(namaKategori);
        return buku;
    }

    private Buku extractBukuOrDefault(JsonObject res, Buku fallback) {
        if (res.has("data") && res.get("data").isJsonObject()) {
            return mapBuku(res.getAsJsonObject("data"));
        }
        return fallback;
    }

    private Map<String, Object> toPayload(Buku b) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id_kategori", b.getIdKategori());
        body.put("isbn", b.getIsbn() != null ? b.getIsbn().trim() : "");
        body.put("judul", b.getJudul() != null ? b.getJudul().trim() : "");
        body.put("penulis", b.getPenulis() != null ? b.getPenulis().trim() : "");
        body.put("penerbit", b.getPenerbit() != null ? b.getPenerbit().trim() : "");
        body.put("tahun_terbit", b.getTahunTerbit());
        body.put("stok", b.getStok());
        body.put("active", b.isAktif() ? 1 : 0);
        return body;
    }

    private void ensureSuccess(JsonObject res) throws IOException {
        if (res == null) {
            throw new IOException("Respons kosong dari server aplikasi.");
        }
        if (res.has("status") && !res.get("status").isJsonNull()) {
            String status = res.get("status").getAsString();
            if (!"success".equalsIgnoreCase(status)) {
                String msg = getString(res, "message", "Operasi buku ditolak oleh server.");
                throw new IOException(msg);
            }
        }
    }

    private void validasiBuku(Buku b) {
        if (b == null) {
            throw new IllegalArgumentException("Data buku tidak boleh kosong.");
        }
        if (b.getIdKategori() <= 0) {
            throw new IllegalArgumentException("Kategori buku wajib dipilih.");
        }
        if (b.getJudul() == null || b.getJudul().isBlank()) {
            throw new IllegalArgumentException("Judul buku tidak boleh kosong.");
        }
        if (b.getPenulis() == null || b.getPenulis().isBlank()) {
            throw new IllegalArgumentException("Penulis buku tidak boleh kosong.");
        }
        if (b.getTahunTerbit() < 1901 || b.getTahunTerbit() > 2155) {
            throw new IllegalArgumentException("Tahun terbit harus berada di antara 1901 hingga 2155.");
        }
        if (b.getStok() < 0) {
            throw new IllegalArgumentException("Stok buku tidak boleh kurang dari 0.");
        }
    }

    private static String getString(JsonObject obj, String key, String defaultVal) {
        String val = getNullableString(obj, key);
        return val != null ? val : defaultVal;
    }

    private static String getNullableString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        return obj.get(key).getAsString();
    }

    private static int getInt(JsonObject obj, String key, int defaultVal) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return defaultVal;
        }
        try {
            return obj.get(key).getAsInt();
        } catch (Exception ex) {
            return defaultVal;
        }
    }

    private static long getLong(JsonObject obj, String key, long defaultVal) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return defaultVal;
        }
        try {
            return obj.get(key).getAsLong();
        } catch (Exception ex) {
            return defaultVal;
        }
    }

    private static boolean getBoolean(JsonObject obj, String key, boolean defaultVal) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return defaultVal;
        }
        JsonElement el = obj.get(key);
        if (el.isJsonPrimitive()) {
            if (el.getAsJsonPrimitive().isBoolean()) {
                return el.getAsBoolean();
            }
            if (el.getAsJsonPrimitive().isNumber()) {
                return el.getAsInt() != 0;
            }
            String s = el.getAsString().trim();
            return "1".equals(s) || "true".equalsIgnoreCase(s);
        }
        return defaultVal;
    }
}
