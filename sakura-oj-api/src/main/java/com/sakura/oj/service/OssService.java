package com.sakura.oj.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * OSS服务
 */
public interface OssService {

    /**
     * 上传 MultipartFile 到对象存储服务
     *
     * @param file 要上传的 MultipartFile 对象
     * @return 上传成功后的返回可访问的URL信息
     */
    String upload(MultipartFile file);
}
