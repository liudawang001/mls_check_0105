package com.mls.check.dto;

import java.io.Serializable;
import java.util.List;

/**
 * 图片搜索响应 DTO
 */
public class PictureSearchResponse implements Serializable {
    private List<PictureInfoVO> pictures;
    private PageInfo pageInfo;
    private SearchMetadata metadata;

    public List<PictureInfoVO> getPictures() { return pictures; }
    public void setPictures(List<PictureInfoVO> pictures) { this.pictures = pictures; }
    public PageInfo getPageInfo() { return pageInfo; }
    public void setPageInfo(PageInfo pageInfo) { this.pageInfo = pageInfo; }
    public SearchMetadata getMetadata() { return metadata; }
    public void setMetadata(SearchMetadata metadata) { this.metadata = metadata; }

    public static class PageInfo {
        private int current;
        private int size;
        private long total;
        private int pages;
        public int getCurrent() { return current; }
        public void setCurrent(int current) { this.current = current; }
        public int getSize() { return size; }
        public void setSize(int size) { this.size = size; }
        public long getTotal() { return total; }
        public void setTotal(long total) { this.total = total; }
        public int getPages() { return pages; }
        public void setPages(int pages) { this.pages = pages; }
    }

    public static class SearchMetadata {
        private String searchType;
        private String description;
        private boolean usedParameterSearch;
        private boolean usedImageSearch;
        public String getSearchType() { return searchType; }
        public void setSearchType(String searchType) { this.searchType = searchType; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public boolean isUsedParameterSearch() { return usedParameterSearch; }
        public void setUsedParameterSearch(boolean usedParameterSearch) { this.usedParameterSearch = usedParameterSearch; }
        public boolean isUsedImageSearch() { return usedImageSearch; }
        public void setUsedImageSearch(boolean usedImageSearch) { this.usedImageSearch = usedImageSearch; }
    }
}




