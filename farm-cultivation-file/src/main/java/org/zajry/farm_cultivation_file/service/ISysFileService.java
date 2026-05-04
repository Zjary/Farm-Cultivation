package org.zajry.farm_cultivation_file.service;

import org.springframework.web.multipart.MultipartFile;
import org.zajry.farm_cultivation_file.domain.FileBindRequest;
import org.zajry.farm_cultivation_file.domain.SysFileRecord;

import java.io.IOException;
import java.util.List;

public interface ISysFileService {

    SysFileRecord upload(MultipartFile file, String bizType, Long bizId, String bizSubType, Long uploadUserId, String uploadUserName) throws IOException;

    SysFileRecord archive(SysFileRecord fileRecord, Long bizId, String bizSubType);

    List<SysFileRecord> selectFileList(SysFileRecord query);

    SysFileRecord selectFileById(Long fileId);

    List<SysFileRecord> selectFilesByBiz(String bizType, Long bizId);

    int deleteFileById(Long fileId);

    int bindFiles(FileBindRequest request);
}
