package service;

import api.ApiClient;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import model.Kategori;

public class KategoriService {
    private final ApiClient apiClient;

    public KategoriService() {
        this(new ApiClient());
    }

    public KategoriService(ApiClient apiClient) {
        this.apiClient = Objects.requireNonNull(apiClient, "ApiClient tidak boleh null.");
    }

    public List<Kategori> getAllKategori() throws Exception {
        JsonObject res = apiClient.get("/kategori");
        ensureSuccess(res);

        List<Kategori> list = new ArrayList<>();
        if (res.has("data") && res.get("data").isJsonArray()) {
            for (JsonElement el : res.getAsJsonArray("data")) {
                if (el.isJsonObject()) {
                    list.add(mapKategori(el.getAsJsonObject()));
                }
            }
        }
        return list;
    }

    public Kategori tambahKategori(Kategori k) throws Exception {
        validasiKategori(k);
        JsonObject res = apiClient.post("/kategori", toPayload(k));
        ensureSuccess(res);
        return extractKategoriOrDefault(res, k);
    }

    public Kategori ubahKategori(Kategori k) throws Exception {
        if (k == null || k.getId() <= 0) {
            throw new IllegalArgumentException("ID kategori tidak valid.");
        }
        validasiKategori(k);
        JsonObject res = apiClient.put("/kategori/" + k.getId(), toPayload(k));
        ensureSuccess(res);
        return extractKategoriOrDefault(res, k);
    }

    public boolean hapusKategori(int id) throws Exception {
        if (id <= 0) {
            throw new IllegalArgumentException("ID kategori tidak valid.");
        }
        JsonObject res = apiClient.delete("/kategori/" + id);
        ensureSuccess(res);
        return true;
    }

    public static Kategori mapKategori(JsonObject obj) {
        int id = getInt(obj, "id", 0);
        String kode = getString(obj, "kode_kategori", getString(obj, "kodeKategori", ""));
        String nama = getString(obj, "nama_kategori", getString(obj, "namaKategori", ""));
        String rak = getString(obj, "rak_lokasi", getString(obj, "rakLokasi", ""));
        return new Kategori(id, kode, nama, rak);
    }

    private Kategori extractKategoriOrDefault(JsonObject res, Kategori fallback) {
        if (res.has("data") && res.get("data").isJsonObject()) {
            return mapKategori(res.getAsJsonObject("data"));
        }
        return fallback;
    }

    private Map<String, Object> toPayload(Kategori k) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("kode_kategori", k.getKodeKategori().trim());
        body.put("nama_kategori", k.getNamaKategori().trim());
        body.put("rak_lokasi", k.getRakLokasi().trim());
        return body;
    }

    private void ensureSuccess(JsonObject res) throws IOException {
        if (res == null) {
            throw new IOException("Respons kosong dari server aplikasi.");
        }
        if (res.has("status") && !res.get("status").isJsonNull()) {
            String status = res.get("status").getAsString();
            if (!"success".equalsIgnoreCase(status)) {
                String msg = getString(res, "message", "Operasi kategori ditolak oleh server.");
                throw new IOException(msg);
            }
        }
    }

    private void validasiKategori(Kategori k) {
        if (k == null) {
            throw new IllegalArgumentException("Data kategori tidak boleh kosong.");
        }
        if (k.getKodeKategori() == null || k.getKodeKategori().isBlank()
                || k.getNamaKategori() == null || k.getNamaKategori().isBlank()
                || k.getRakLokasi() == null || k.getRakLokasi().isBlank()) {
            throw new IllegalArgumentException("Kode kategori, nama kategori, dan lokasi rak wajib diisi.");
        }
    }

    private static String getString(JsonObject obj, String key, String defaultVal) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return defaultVal;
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
}
