package com.netflix.search.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

@Document(indexName = "videos")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VideoDocument {
    @Id
    private String id;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String title;

    @Field(type = FieldType.Text)
    private String description;

    @Field(type = FieldType.Keyword)
    private List<String> genres;

    @Field(type = FieldType.Text)
    private List<String> cast;

    @Field(type = FieldType.Integer)
    private Integer releaseYear;

    @Field(type = FieldType.Float)
    private Double rating;

    @Field(type = FieldType.Keyword)
    private String thumbnailUrl;
}
