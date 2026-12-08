package worker;

import java.util.List;
import java.util.function.Consumer;
import javax.swing.SwingWorker;
import model.Buku;
import service.BukuService;

public class BukuLoadWorker extends SwingWorker<List<Buku>, Void> {
    private final BukuService bukuService;
    private final String keyword;
    private final Integer idKategori;
    private final int page;
    private final int pageSize;
    private final Consumer<List<Buku>> onSuccess;
    private final Consumer<Exception> onError;

    public BukuLoadWorker(BukuService bukuService, String keyword, Integer idKategori,
                          int page, int pageSize, Consumer<List<Buku>> onSuccess,
                          Consumer<Exception> onError) {
        this.bukuService = bukuService;
        this.keyword = keyword;
        this.idKategori = idKategori;
        this.page = page;
        this.pageSize = pageSize;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected List<Buku> doInBackground() throws Exception {
        return bukuService.cariBuku(keyword, idKategori, page, pageSize);
    }

    @Override
    protected void done() {
        try {
            List<Buku> hasil = get();
            if (onSuccess != null) {
                onSuccess.accept(hasil);
            }
        } catch (Exception ex) {
            if (onError != null) {
                onError.accept(ex);
            }
        }
    }
}