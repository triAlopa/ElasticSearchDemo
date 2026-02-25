package com.chen;

import org.apache.http.HttpHost;
import org.elasticsearch.action.admin.indices.delete.DeleteIndexRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.common.xcontent.XContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class IndexTest {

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

    @Test
    void testSoutv() {
        System.out.println("client = " + client);
    }

    @Test
    void testDelIndex() throws IOException {
        DeleteIndexRequest deleteIndexRequest = new DeleteIndexRequest("person");

        client.indices().delete(
                deleteIndexRequest
                , RequestOptions.DEFAULT);
    }

    @Test
    void testIndex() throws IOException {
        CreateIndexRequest createIndexRequest = new CreateIndexRequest("person");

        createIndexRequest.source(INDEX_TEMPLATE, XContentType.JSON);

        client.indices().create(
                createIndexRequest, RequestOptions.DEFAULT
        );
    }

    public static String INDEX_TEMPLATE = """
            {
              "mappings": {
                "properties": {
                  "id":{
                  "type": "text"
                  },
                  "info":{
                    "type": "text",
                    "index": true,
                    "analyzer": "ik_max_word"
                  },
                  "age":{
                    "type": "byte",
                    "index": true
                  },
                  "email":{
                    "type": "keyword",
                    "index": false
                  },
                  "name":{
                    "type": "text"
                  }
                }
              }
            }""";


}
