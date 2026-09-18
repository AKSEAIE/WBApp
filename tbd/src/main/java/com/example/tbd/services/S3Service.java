package com.example.tbd.services;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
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

    private S3Client s3Client;

    @Value("${r2.link}")
    private String endpoint;

    @Value("${aws.cdn.link}")
    private String cdn;

    @Value("${r2.aid}")
    private String accessId;

    @Value("${r2.ak}")
    private String accessKey;

    S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String addObject(Long objectId, MultipartFile image) throws InvalidRequestException, TooManyPartsException, EncryptionTypeMismatchException, S3Exception, AwsServiceException, SdkClientException, IOException{
        this.s3Client = S3Client.builder().endpointOverride(URI.create(endpoint)).region(Region.of("auto")).credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessId, accessKey))).build();
        String key = "listing/" + objectId + "/" + UUID.randomUUID() + getExtension(image.getOriginalFilename());
        PutObjectRequest request = PutObjectRequest.builder().bucket("wbapp-images").key(key).contentType(image.getContentType()).build();
        this.s3Client.putObject(request, RequestBody.fromInputStream(image.getInputStream(), image.getSize()));
        return key;
    }

    public String getExtension(String url){
        int index = url.lastIndexOf(".");
        return index == -1 ? "" : url.substring(index);
    }

    public String retrieveObject(String keyName){
        return cdn + "/" + keyName;

    }


}
