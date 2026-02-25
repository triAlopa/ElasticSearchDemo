package com.chen;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.mapper.PersonMapper;
import com.chen.pojo.Person;
import com.chen.service.IPersonService;
import lombok.SneakyThrows;
import org.apache.http.HttpHost;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.rest.RestStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@SpringBootTest
public class DocumentTest {

    private RestHighLevelClient client;

    @BeforeEach
    void setUp() {
        // set your ip and port
        RestClientBuilder builder =
                RestClient.builder(
                        new HttpHost("192.168.100.138", 9200, "http")
                );
        client = new RestHighLevelClient(builder);
    }

    @AfterEach
    void tearDown() throws IOException {
        if (client != null) client.close();
    }


    @Autowired
    private IPersonService personService;

    @SneakyThrows
    @Test
    void testAddDoc() {
        //1.查出数据
        Person person = personService.getById(199L);
        //2.转为json
        String jsonStr = JSONUtil.toJsonStr(person);
        //3.创建请求体
        IndexRequest indexRequest = new IndexRequest("person").id(person.getId() + "");
        //4.设定资源内容 以及格式
        indexRequest.source(jsonStr, XContentType.JSON);
        //5，发出请求
        client.index(indexRequest, RequestOptions.DEFAULT);
    }

    @SneakyThrows
    @Test
    void testGetDoc() {
        GetRequest getRequest = new GetRequest("person", "199");
        String source = client.get(getRequest, RequestOptions.DEFAULT).getSourceAsString();
        Person person = JSONUtil.toBean(source, Person.class);
        System.out.println("person = " + person);
    }

    @SneakyThrows
    @Test
    void testDelDoc() {
        DeleteRequest deleteRequest = new DeleteRequest("person", "199");

        RestStatus status = client.delete(deleteRequest, RequestOptions.DEFAULT)
                .status();
        System.out.println("status = " + status);
    }

    @SneakyThrows
    @Test
    void testUpdateDoc() {
        UpdateRequest updateRequest = new UpdateRequest("person", "199");

        updateRequest.doc(
                "name", "updateName",
                "age", 123
        );
        client.update(updateRequest, RequestOptions.DEFAULT);
    }

    @Test
    @SneakyThrows
    void testBulkAddDoc() {
        BulkRequest bulkRequest = new BulkRequest();
        int current =1;
        while (true) {
            Page<Person> page = new Page(current, 50);
            List<Person> list = personService
                    .lambdaQuery()
                    .page(page)
                    .getRecords();
            if (CollectionUtil.isEmpty(list)) {
                return;
            }

            for (Person p : list) {
                String jsonStr = JSONUtil.toJsonStr(p);
                IndexRequest indexRequest = new IndexRequest("person").id(p.getId() + "");
                indexRequest.source(jsonStr, XContentType.JSON);
                bulkRequest.add(indexRequest);
            }
            client.bulk(bulkRequest, RequestOptions.DEFAULT);
            current++;
        }

    }


    @Test
    void testBatchInsert() {
        Random random = new Random();
        List<Person> list = new ArrayList<>(200);

        for (int i = 0; i < 200; i++) {
            Person p = new Person();
            int age = random.nextInt(130) + 1;
            p.setAge(age);
            p.setEmail("zhangsan" + i + "@qq.com");
            p.setInfo("this is info" + i);
            p.setName("personName" + i);
            list.add(p);
        }

        personService.saveBatch(list);
    }
}
