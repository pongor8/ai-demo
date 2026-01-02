package org.example;

import org.example.tools.CourseTools;
import org.example.utils.VectorDistanceUtils;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;

import java.util.Arrays;
import java.util.List;

@SpringBootTest
public class TestVector {
    @Autowired
    private OpenAiEmbeddingModel embeddingModel;
    @Autowired
    private CourseTools courseTools;
    @Autowired
    private VectorStore vectorStore;

    @Test
    public void testVector(){
        String query = "太空";
        // 1.2.用来做比较的文本
        String[] texts = new String[]{
                "哈马斯称加沙下阶段停火谈判仍在进行 以方尚未做出承诺",
                "土耳其、芬兰、瑞典与北约代表将继续就瑞典“入约”问题进行谈判",
                "日本航空基地水井中检测出有机氟化物超标",
                "国家游泳中心（水立方）：恢复游泳、嬉水乐园等水上项目运营",
                "我国首次在空间站开展舱外辐射生物学暴露实验",
        };
        float[] embed = embeddingModel.embed(query);
        //System.out.println(Arrays.toString(embed));

        List<float[]> newsVector = embeddingModel.embed(Arrays.asList(texts));
        for (float[] news : newsVector) {
            double v1 = VectorDistanceUtils.euclideanDistance(news,embed);
            System.out.println("v1="+v1);
        }
        for (float[] news : newsVector) {
            double v2 = VectorDistanceUtils.cosineDistance(news, embed);
            System.out.println("v2="+v2);
        }
    }

    @Test
    public void testPdf(){
        FileSystemResource fileSystemResource = new FileSystemResource("D:\\temp\\中二知识笔记.pdf");
        PagePdfDocumentReader pagePdfDocumentReader = new PagePdfDocumentReader(fileSystemResource, PdfDocumentReaderConfig
                .builder()
                .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                .withPagesPerDocument(1)
                .build());
        List<Document> documents = pagePdfDocumentReader.read();
        //System.out.println("documents:"+documents);

        vectorStore.add(documents);
        String query = "集体主义教育";
        List<Document> documents1 = vectorStore.similaritySearch(SearchRequest.builder()
                .query(query)
                        .topK(1)
                        .similarityThreshold(0.5)
                .filterExpression("file_name == '中二知识笔记.pdf'")
                .build());
        System.out.println("document1"+documents1);
    }
}
