package worker;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingWorker;
import model.Buku;
import model.BukuSearchResult;
import service.BukuService;

public class BukuLoadWorker extends SwingWorker<BukuSearchResult, String> {
    private static final Logger LOGGER = Logger.getLogger(BukuLoadWorker.class.getName());

    private final BukuService bukuService;
    private final String keyword;
    private final Integer idKategori;
    private final int page;
    private final int pageSize;
    private final Consumer<BukuSearchResult> onSuccess;
    private final Consumer<Exception> onError;
    private final Consumer<String> onProgress;

    public BukuLoadWorker(BukuService bukuService, String keyword, Integer idKategori,
                          int page, int pageSize, Consumer<List<Buku>> onListSuccess,
                          Consumer<Exception> onError) {
        this(
            bukuService,
            keyword,
            idKategori,
            page,
            pageSize,
            result -> {
                if (onListSuccess != null) {
                    onListSuccess.accept(result != null ? result.getItems() : Collections.emptyList());
                }
            },
            onError,
            null
        );
    }

    public BukuLoadWorker(BukuService bukuService, String keyword, Integer idKategori,
                          int page, int pageSize, Consumer<BukuSearchResult> onSuccess,
                          Consumer<Exception> onError, Consumer<String> onProgress) {
        this.bukuService = Objects.requireNonNull(bukuService, "BukuService tidak boleh null.");
        this.keyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        this.idKategori = idKategori;
        this.page = Math.max(1, page);
        this.pageSize = Math.max(1, pageSize);
        this.onSuccess = onSuccess;
        this.onError = onError;
        this.onProgress = onProgress;
    }

    @Override
    protected BukuSearchResult doInBackground() throws Exception {
        if (isCancelled()) {
            return new BukuSearchResult(Collections.emptyList(), page, pageSize, false);
        }

        setProgress(0);
        if (keyword != null) {
            publish("Mencari buku \"" + keyword + "\" via REST API (halaman " + page + ")...");
        } else {
            publish("Memuat data buku halaman " + page + " via REST API...");
        }

        BukuSearchResult hasil = bukuService.cariBukuPage(keyword, idKategori, page, pageSize);
        if (hasil == null) {
            hasil = new BukuSearchResult(Collections.emptyList(), page, pageSize, false);
        }

        if (isCancelled()) {
            return new BukuSearchResult(Collections.emptyList(), page, pageSize, false);
        }

        setProgress(100);
        publish("Berhasil memuat " + hasil.getItems().size() + " data buku (halaman " + page + ").");
        return hasil;
    }

    @Override
    protected void process(List<String> chunks) {
        if (isCancelled() || onProgress == null || chunks == null || chunks.isEmpty()) {
            return;
        }
        String latestStatus = chunks.get(chunks.size() - 1);
        onProgress.accept(latestStatus);
    }

    @Override
    protected void done() {
        if (isCancelled()) {
            return;
        }

        try {
            BukuSearchResult hasil = get();
            if (onSuccess != null) {
                onSuccess.accept(
                    hasil != null ? hasil : new BukuSearchResult(Collections.emptyList(), page, pageSize, false)
                );
            }
        } catch (CancellationException ex) {
            LOGGER.log(Level.FINE, "Pemuatan data buku halaman " + page + " dibatalkan.", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            handleError(ex);
        } catch (ExecutionException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            if (cause instanceof Exception) {
                handleError((Exception) cause);
            } else {
                handleError(ex);
            }
        }
    }

    private void handleError(Exception error) {
        LOGGER.log(Level.SEVERE, "Gagal memuat data buku (halaman " + page + ").", error);
        if (onError != null) {
            onError.accept(error);
        }
    }
}
