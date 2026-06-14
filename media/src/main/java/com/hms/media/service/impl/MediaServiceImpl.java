package com.hms.media.service.impl;

import com.hms.media.dto.MediaFileDTO;
import com.hms.media.entity.MediaFile;
import com.hms.media.enums.Storage;
import com.hms.media.exception.HmsException;
import com.hms.media.repository.MediaFileRepository;
import com.hms.media.service.MediaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MediaServiceImpl implements MediaService {
    private final MediaFileRepository mediaFileRepository;
    @Override
    public MediaFileDTO storeFile(MultipartFile file) throws HmsException, IOException {
        MediaFile mediaFile = MediaFile.builder()
                .name(file.getOriginalFilename())
                .type(file.getContentType())
                .size(file.getSize())
                .data(file.getBytes())
                .storage(Storage.DB)
                .build();
        MediaFile savedFile = mediaFileRepository.save(mediaFile);

        return MediaFileDTO.builder()
                .id(savedFile.getId())
                .name(savedFile.getName())
                .type(savedFile.getType())
                .size(savedFile.getSize())
                .build();
    }

    @Override
    public Optional<MediaFile> getFileById(Long id) throws HmsException {
        return mediaFileRepository.findById(id);
    }
}
