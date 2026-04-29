package com.mls.check.service;

import com.mls.check.dto.PictureSearchRequest;
import com.mls.check.dto.PictureSearchResponse;
import com.mls.check.dto.CategoryCount;

import java.util.List;

public interface PictureSearchService {
    PictureSearchResponse search(PictureSearchRequest request);
    List<CategoryCount> getCategoriesWithCount();
}




