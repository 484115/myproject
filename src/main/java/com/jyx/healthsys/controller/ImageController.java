package com.jyx.healthsys.controller;

import ch.qos.logback.core.util.TimeUtil;
import com.aliyun.oss.OSS;
import com.jyx.Data_unification.Unification;
import com.jyx.healthsys.entity.ResourceImage;
import com.jyx.healthsys.service.IImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/resource")
@RequiredArgsConstructor
public class ImageController {
    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;
    private final OSS ossClient;
    private final IImageService imageService;
    private final RabbitTemplate rabbitTemplate;
     @GetMapping("/list")
    public Unification<List<ResourceImage>> getImageUrl(){
         List<ResourceImage> list = imageService.list();
         return Unification.success(list);
     }
     @PostMapping("/add")
    public Unification<?> addImage(@RequestBody ResourceImage resourceImage){
         resourceImage.setDateAdded(LocalDate.now());
         boolean result = imageService.save(resourceImage);
         if (result){
             return Unification.success("添加成功");
         }
         return Unification.fail("添加失败");
     }
     @DeleteMapping("delete/{id}")
    public Unification<?> deleteImage(@PathVariable("id") Integer id){
         ResourceImage byid = imageService.getById(id);
         rabbitTemplate.convertAndSend("image.exchange", "image.delete",byid.getUrl());
         //删除oss 文件
         //ossClient.deleteObject(bucketName,imageService.getById(id).getUrl());
         boolean result = imageService.removeById(id);
         if (result){
             return Unification.success("删除成功");
         }
         return Unification.fail("删除失败");
     }
}
