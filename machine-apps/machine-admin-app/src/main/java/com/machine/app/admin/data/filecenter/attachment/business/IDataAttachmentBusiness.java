package com.machine.app.admin.data.filecenter.attachment.business;

import com.machine.app.admin.data.filecenter.attachment.controller.vo.response.DataAttachmentVersionResponseVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IDataAttachmentBusiness {

    String uploadTemp(MultipartFile file);

    String thumbnail(String attachmentId);

    List<String> batchThumbnail(String attachmentId);

    Map<String, String> mapThumbnail(Set<String> attachmentIdSet);

    String preview(String attachmentId);

    List<String> batchPreview(String attachmentId);
    
    String download(String attachmentId);

    List<String> batchDownload(String attachmentId);

    List<DataAttachmentVersionResponseVo> listVersion(String attachmentId);
}
