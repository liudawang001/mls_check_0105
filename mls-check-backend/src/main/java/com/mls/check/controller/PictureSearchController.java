package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.dto.PictureSearchRequest;
import com.mls.check.dto.PictureSearchResponse;
import com.mls.check.dto.CategoryCount;
import com.mls.check.service.PictureSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 图片综合查询控制器（以图搜图支持）
 */
@Slf4j
@RestController
@RequestMapping("/api/picture-search")
public class PictureSearchController {

    @Autowired
    private PictureSearchService pictureSearchService;

    @PostMapping("/search")
    public Result<PictureSearchResponse> comprehensiveSearch(
            @RequestParam(value = "searchType", required = false) String searchType,
            @RequestParam(value = "productId", required = false) String productId,
            @RequestParam(value = "field01", required = false) String field01,
            @RequestParam(value = "field02", required = false) String field02,
            @RequestParam(value = "referenceImage", required = false) MultipartFile referenceImage,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {

        log.info("图片搜索请求，type={}, productId={}, field01={}, field02={}, page={}, size={}",
                searchType, productId, field01, field02, page, size);

        PictureSearchRequest request = new PictureSearchRequest();
        request.setSearchType(searchType);
        request.setProductId(productId);
        request.setField01(field01);
        request.setField02(field02);
        request.setReferenceImage(referenceImage);
        request.setPage(page);
        request.setSize(size);

        PictureSearchResponse response = pictureSearchService.search(request);
        return Result.success(response);
    }

    @GetMapping("/categories")
    public Result<List<CategoryCount>> getCategories() {
        List<CategoryCount> categories = pictureSearchService.getCategoriesWithCount();
        return Result.success(categories);
    }
}




