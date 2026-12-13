package com.machine.app.admin.data.filecenter.attachment.business;

import com.machine.app.admin.data.filecenter.attachment.controller.vo.response.DataAttachmentCurrentFileResponseVo;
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

    /**
     * 按附件ID集合批量获取当前版本的文件（含文件ID、文件名与访问地址），
     * 用于编辑场景回传「变动后完整文件ID集合」
     */
    Map<String, List<DataAttachmentCurrentFileResponseVo>> mapCurrentFile(Set<String> attachmentIdSet);

    List<DataAttachmentVersionResponseVo> listVersion(String attachmentId);
}
