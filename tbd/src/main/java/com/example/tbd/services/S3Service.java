package com.example.tbd.services;

import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.EncryptionTypeMismatchException;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.InvalidRequestException;
import software.amazon.awssdk.services.s3.model.InvalidWriteOffsetException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.TooManyPartsException;

@Service
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.bucketName}")
    private String bucketName;

    @Value("${aws.cdn.link}")
    private String cdn;

    S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String addObject(Long objectId, MultipartFile image) throws InvalidRequestException, InvalidWriteOffsetException, TooManyPartsException, EncryptionTypeMismatchException, S3Exception, AwsServiceException, SdkClientException, IOException{
        String key = "listing/" + objectId + "/" + UUID.randomUUID() + getExtension(image.getOriginalFilename());
        PutObjectRequest request = PutObjectRequest.builder().bucket(bucketName).key(key).build();
        this.s3Client.putObject(request, RequestBody.fromInputStream(image.getInputStream(), image.getSize()));
        return key;
    }

    public String getExtension(String url){
        int index = url.indexOf(".");
        String extension = url.substring(index);
        System.out.println(extension);
        return extension;
    }

    public String retrieveObject(String keyName){
        return cdn + keyName;
        
    }


}
