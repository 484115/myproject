package com.jyx.healthsys.Lisent;

import com.aliyun.oss.ClientException;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URL;

@Component
@RequiredArgsConstructor
public class AliOSSLisent {
    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;
    private final OSS ossClient;
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name="image.delete.queue"),
            exchange = @Exchange(name = "image.exchange",type = "direct"),
            key="image.delete"
            ))
    public void OSSDelete(String url){

        try {
            URL netUrl = new URL(url);
            String objectName = netUrl.getPath().substring(1); // 截掉开头的斜杠 "/"
            ossClient.deleteObject(bucketName,url);
        }catch (Exception e){
            throw new AmqpRejectAndDontRequeueException(e);
        }
//        System.out.println("\n====== ⚡ 开始执行 OSS 销毁协议 ⚡ ======");
//        System.out.println("1. 接收到的原始 URL: " + url);
//
//        try {
//            URL netUrl = new URL(url);
//            String objectName = netUrl.getPath().substring(1);
//
//            System.out.println("2. 剥离出的 ObjectName: [" + objectName + "]");
//            System.out.println("3. 当前注入的 BucketName: [" + bucketName + "]");
//
//            // 执行删除
//            ossClient.deleteObject(bucketName, objectName);
//
//            System.out.println("4. 📦 阿里云已确认接收！如果文件存在，现已被销毁。");
//            System.out.println("============================================\n");
//
//        } catch (OSSException oe) {
//            System.err.println("\n❌ OSS 服务器拒绝了删除请求！");
//            System.err.println("错误信息: " + oe.getErrorMessage());
//            System.err.println("错误代码 (ErrorCode): " + oe.getErrorCode());
//            // 重点看 ErrorCode，如果是 AccessDenied，说明是权限问题
//            throw new AmqpRejectAndDontRequeueException(oe);
//
//        } catch (ClientException ce) {
//            System.err.println("\n❌ OSS 客户端连接发生异常！" + ce.getMessage());
//            throw new AmqpRejectAndDontRequeueException(ce);
//        } catch (Exception e) {
//            System.err.println("\n❌ URL 解析失败: " + url);
//            throw new AmqpRejectAndDontRequeueException(e);
//        }
    }
}
