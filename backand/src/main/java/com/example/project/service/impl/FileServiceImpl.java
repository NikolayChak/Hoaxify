package com.example.project.service.impl;

import com.example.project.configuration.AppConfiguration;
import com.example.project.model.FileAttachment;
import com.example.project.repository.FileAttachmentRepository;
import com.example.project.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.tika.Tika;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class FileServiceImpl implements FileService {

    private final AppConfiguration appConfiguration;
    private final FileAttachmentRepository fileAttachmentRepository;
    private final Tika tika;

    @Override
    public String saveProfileImage(String base64Image) throws IOException {
        String imageName = getRandomName();
        byte[] decodedBytes = Base64.getDecoder().decode(base64Image);
        File target = new File(appConfiguration.getFullProfileImagesPath() + "/" + imageName);
        FileUtils.writeByteArrayToFile(target, decodedBytes);
        log.info("Профильное изображение успешно сохранено: {}", imageName);
        return imageName;
    }

    private String getRandomName() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    @Override
    public String detectType(byte[] fileArr) {
        String detectedType = tika.detect(fileArr);
        log.debug("Обнаружен тип файла: {}", detectedType);
        return detectedType;
    }

    @Override
    public void deleteProfileImage(String image) {
        try {
            boolean deleted = Files.deleteIfExists(Paths.get(appConfiguration.getFullProfileImagesPath() + "/" + image));
            if (deleted) {
                log.info("Профильное изображение удалено: {}", image);
            } else {
                log.warn("Профильное изображение не найдено для удаления: {}", image);
            }
        } catch (IOException e) {
            log.error("Не удалось удалить профильное изображение: {}", image, e);
        }
    }

    @Override
    public FileAttachment saveAttachment(MultipartFile file) {
        FileAttachment fileAttachment = new FileAttachment();
        fileAttachment.setDate(new Date());
        String randomName = getRandomName();
        fileAttachment.setName(randomName);

        File target = new File(appConfiguration.getFullAttachmentsPath() + "/" + randomName);
        try {
            byte[] fileAsByte = file.getBytes();
            FileUtils.writeByteArrayToFile(target, fileAsByte);
            fileAttachment.setFileType(detectType(fileAsByte));
            log.info("Вложение успешно сохранено: {}", randomName);
        } catch (IOException e) {
            log.error("Ошибка при сохранении вложения: {}", randomName, e);
        }

        return fileAttachmentRepository.save(fileAttachment);
    }

    @Override
    @Scheduled(fixedRate = 60 * 60 * 1000)
    public void cleanupStorage() {
        Date oneHourAgo = new Date(System.currentTimeMillis() - (60 * 60 * 1000));
        List<FileAttachment> oldFiles = fileAttachmentRepository.findByDateBeforeAndHoaxIsNull(oneHourAgo);
        log.info("Запущена очистка хранилища. Найдено устаревших файлов: {}", oldFiles.size());
        for (FileAttachment file : oldFiles) {
            deleteAttachmentImage(file.getName());
            fileAttachmentRepository.deleteById(file.getId());
            log.info("Удалено устаревшее вложение: {}", file.getName());
        }
    }

    @Override
    public void deleteAttachmentImage(String image) {
        try {
            boolean deleted = Files.deleteIfExists(Paths.get(appConfiguration.getFullAttachmentsPath() + "/" + image));
            if (deleted) {
                log.info("Изображение вложения удалено: {}", image);
            } else {
                log.warn("Изображение вложения не найдено для удаления: {}", image);
            }
        } catch (IOException e) {
            log.error("Ошибка при удалении изображения вложения: {}", image, e);
        }
    }
}
