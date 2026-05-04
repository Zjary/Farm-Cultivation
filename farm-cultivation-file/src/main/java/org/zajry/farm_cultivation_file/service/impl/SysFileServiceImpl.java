package org.zajry.farm_cultivation_file.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.zajry.farm_cultivation_file.domain.FileBindRequest;
import org.zajry.farm_cultivation_file.domain.SysFileBizLink;
import org.zajry.farm_cultivation_file.domain.SysFileRecord;
import org.zajry.farm_cultivation_file.mapper.SysFileBizLinkMapper;
import org.zajry.farm_cultivation_file.mapper.SysFileRecordMapper;
import org.zajry.farm_cultivation_file.service.ISysFileService;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class SysFileServiceImpl implements ISysFileService {

    private final String uploadDir = "D:/develop/java/FarmCultivation/uploads/";

    @Autowired
    private SysFileRecordMapper fileRecordMapper;

    @Autowired
    private SysFileBizLinkMapper fileBizLinkMapper;

    @Override
    @Transactional
    public SysFileRecord upload(MultipartFile file, String bizType, Long bizId, String bizSubType, Long uploadUserId, String uploadUserName) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String originalName = file.getOriginalFilename();
        String extension = getExtension(originalName);
        String fileName = UUID.randomUUID() + extension;
        File dest = new File(uploadDir + fileName);
        file.transferTo(dest);

        SysFileRecord record = new SysFileRecord();
        record.setFileName(fileName);
        record.setOriginalName(originalName == null ? fileName : originalName);
        record.setFilePath(dest.getAbsolutePath());
        record.setFileUrl("/file/download/" + fileName);
        record.setFileExt(extension.startsWith(".") ? extension.substring(1).toUpperCase() : extension.toUpperCase());
        record.setFileSize(file.getSize());
        record.setContentType(file.getContentType());
        record.setBizType(bizType);
        record.setUploadUserId(uploadUserId);
        record.setUploadUserName(uploadUserName);
        record.setStatus("0");
        record.setDelFlag("0");
        fileRecordMapper.insertFileRecord(record);

        if (hasText(bizType) && bizId != null) {
            insertBizLink(record.getFileId(), bizType, bizId, bizSubType, null);
        }
        return record;
    }

    @Override
    @Transactional
    public SysFileRecord archive(SysFileRecord fileRecord, Long bizId, String bizSubType) {
        if (fileRecord == null || !hasText(fileRecord.getFileName()) || !hasText(fileRecord.getFilePath())) {
            throw new IllegalArgumentException("文件归档信息不完整");
        }
        fileRecord.setOriginalName(hasText(fileRecord.getOriginalName()) ? fileRecord.getOriginalName() : fileRecord.getFileName());
        fileRecord.setFileUrl(hasText(fileRecord.getFileUrl()) ? fileRecord.getFileUrl() : "/file/download/" + fileRecord.getFileName());
        fileRecord.setFileExt(hasText(fileRecord.getFileExt()) ? fileRecord.getFileExt() : extensionWithoutDot(fileRecord.getFileName()));
        fileRecord.setStatus(hasText(fileRecord.getStatus()) ? fileRecord.getStatus() : "0");
        fileRecord.setDelFlag(hasText(fileRecord.getDelFlag()) ? fileRecord.getDelFlag() : "0");
        fileRecordMapper.insertFileRecord(fileRecord);

        if (hasText(fileRecord.getBizType()) && bizId != null) {
            insertBizLink(fileRecord.getFileId(), fileRecord.getBizType(), bizId, bizSubType, null);
        }
        return fileRecord;
    }

    @Override
    public List<SysFileRecord> selectFileList(SysFileRecord query) {
        return fileRecordMapper.selectFileRecordList(query);
    }

    @Override
    public SysFileRecord selectFileById(Long fileId) {
        return fileRecordMapper.selectFileRecordById(fileId);
    }

    @Override
    public List<SysFileRecord> selectFilesByBiz(String bizType, Long bizId) {
        return fileRecordMapper.selectFileRecordByBiz(bizType, bizId);
    }

    @Override
    @Transactional
    public int deleteFileById(Long fileId) {
        fileBizLinkMapper.deleteFileBizLinkByFileId(fileId);
        return fileRecordMapper.deleteFileRecordById(fileId);
    }

    @Override
    @Transactional
    public int bindFiles(FileBindRequest request) {
        if (request == null || request.getFileIds() == null || request.getFileIds().isEmpty()) {
            return 0;
        }
        int rows = 0;
        for (Long fileId : request.getFileIds()) {
            rows += insertBizLink(fileId, request.getBizType(), request.getBizId(), request.getBizSubType(), request.getRemark());

            SysFileRecord record = new SysFileRecord();
            record.setFileId(fileId);
            record.setBizType(request.getBizType());
            fileRecordMapper.updateFileRecord(record);
        }
        return rows;
    }

    public String getUploadDir() {
        return uploadDir;
    }

    private int insertBizLink(Long fileId, String bizType, Long bizId, String bizSubType, String remark) {
        SysFileBizLink link = new SysFileBizLink();
        link.setFileId(fileId);
        link.setBizType(bizType);
        link.setBizId(bizId);
        link.setBizSubType(bizSubType);
        link.setSortNo(0);
        link.setRemark(remark);
        return fileBizLinkMapper.insertFileBizLink(link);
    }

    private String getExtension(String originalName) {
        if (!hasText(originalName) || !originalName.contains(".")) {
            return "";
        }
        return originalName.substring(originalName.lastIndexOf("."));
    }

    private String extensionWithoutDot(String fileName) {
        String extension = getExtension(fileName);
        return extension.startsWith(".") ? extension.substring(1).toUpperCase() : extension.toUpperCase();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
