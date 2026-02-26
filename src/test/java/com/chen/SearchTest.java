package com.chen;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chen.pojo.Person;
import com.chen.service.IPersonService;
import lombok.SneakyThrows;
import org.apache.http.HttpHost;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.delete.DeleteRequest;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.text.Text;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.rest.RestStatus;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.Aggregation;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.SortOrder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@SpringBootTest
public class SearchTest {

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


    @SneakyThrows
    @Test
    void testMatchAllSearch() {
        //1.创建`request`对象
        SearchRequest searchRequest = new SearchRequest("person");
        //2.准备请求参数
        searchRequest.source()
                .query(
                        QueryBuilders.matchAllQuery()
                );
        //3.发出查询请求，获取请求数据
        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        //4.层层解析
        SearchHit[] hits = searchResponse
                .getHits()
                .getHits();

        if (hits == null || hits.length == 0) return;

        for (SearchHit hit : hits) {
            Person person = JSONUtil.toBean(hit.getSourceAsString(), Person.class);
            System.out.println(person);
        }
    }

    @SneakyThrows
    @Test
    void testNoSimpleQuery() {
        //1.创建`request`对象
        SearchRequest searchRequest = new SearchRequest("person");
        //2.准备请求参数
        searchRequest.source()
                .query(
                        QueryBuilders.boolQuery()
                                .must(QueryBuilders.matchQuery("info", "info51"))
                                .mustNot(QueryBuilders.termQuery("name", "personName52"))
                )
                .from(0)
                .size(10)
                .sort("age", SortOrder.ASC)
                .highlighter(
                        SearchSourceBuilder.highlight()
                                .field("info")
                                .preTags("<span style='color:red'>")
                                .postTags("</span>")

                );
        //3.发出查询请求，获取请求数据
        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);
        //4.层层解析
        SearchHit[] hits = searchResponse
                .getHits()
                .getHits();

        if (hits == null || hits.length == 0) return;

        for (SearchHit hit : hits) {
            Map<String, HighlightField> fieldMap = hit.getHighlightFields();
            Person person = JSONUtil.toBean(hit.getSourceAsString(), Person.class);
            if (CollectionUtil.isNotEmpty(fieldMap)) {
                Text info = fieldMap.get("info").fragments()[0];
                person.setInfo(info.string());
            }
            System.out.println("person = " + person);
            //person = Person(id=299, email=zhangsan101@qq.com, age=3, info=this is <span style='color:red'>info</span>101, name=personName101)

        }
    }

    @Test
    @SneakyThrows
    void testBucketQuery() {
        //1.创建`request`对象
        SearchRequest searchRequest = new SearchRequest("person");
        //2.准备请求参数
        searchRequest.source()
                .size(0)
                .aggregation(AggregationBuilders
                        .terms("agg_age_category")
                        .field("age")
                        .size(20)
                );

        SearchResponse searchResponse = client.search(searchRequest, RequestOptions.DEFAULT);

        //4.层层解析
        Aggregations aggregations = searchResponse.getAggregations();

        //Aggregation是个超类，我们用java的多态，使用Terms来接受，因为我们之前就用terms分类
        Terms category = aggregations.get("agg_age_category");
        List<? extends Terms.Bucket> buckets = category.getBuckets();

        if(CollectionUtil.isEmpty(buckets)) return;

        for (Terms.Bucket bucket : buckets) {
            String key = bucket.getKeyAsString();
            System.out.println("key = " + key);
            long docCount = bucket.getDocCount();
            System.out.println("docCount = " + docCount);
        }
    }
}
