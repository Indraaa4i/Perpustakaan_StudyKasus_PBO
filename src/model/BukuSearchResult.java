package model;

import java.util.Collections;
import java.util.List;

public class BukuSearchResult {
    private final List<Buku> items;
    private final int page;
    private final int limit;
    private final boolean hasMore;

    public BukuSearchResult(List<Buku> items, int page, int limit, boolean hasMore) {
        this.items = (items != null) ? items : Collections.emptyList();
        this.page = Math.max(1, page);
        this.limit = Math.max(1, limit);
        this.hasMore = hasMore;
    }

    public List<Buku> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getLimit() {
        return limit;
    }

    public boolean isHasMore() {
        return hasMore;
    }
}
