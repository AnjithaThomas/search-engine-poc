package com.searchengine.search_poc.search.lucene;


import com.searchengine.search_poc.model.Property;
import com.searchengine.search_poc.repository.PropertyRepository;
import com.searchengine.search_poc.search.SearchService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.ByteBuffersDirectory;
import org.apache.lucene.store.Directory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class LuceneSearchService implements SearchService {

    private final PropertyRepository propertyRepository;

    private Directory directory;
    private StandardAnalyzer analyzer;

    @PostConstruct
    public void buildIndex() throws IOException {
        System.out.println("===> LUCENE INDEX BUILDING STARTED!");

        log.info("Building Lucene index...");
        long startTime = System.currentTimeMillis();

        directory = new ByteBuffersDirectory();
        analyzer = new StandardAnalyzer();

        IndexWriterConfig config =
                new IndexWriterConfig(analyzer);

        try (IndexWriter writer =
                     new IndexWriter(directory, config)) {

            List<Property> properties =
                    propertyRepository.findAll();

            for (Property property : properties) {
                Document doc = new Document();

                doc.add(new StoredField(
                        "id",
                        property.getId()));
                doc.add(new TextField(
                        "title",
                        property.getTitle() != null ?
                                property.getTitle() : "",
                        Field.Store.YES));
                doc.add(new TextField(
                        "description",
                        property.getDescription() != null ?
                                property.getDescription() : "",
                        Field.Store.YES));
                doc.add(new StringField(
                        "city",
                        property.getCity() != null ?
                                property.getCity() : "",
                        Field.Store.YES));
                doc.add(new StringField(
                        "propertyType",
                        property.getPropertyType() != null ?
                                property.getPropertyType() : "",
                        Field.Store.YES));
                doc.add(new DoublePoint(
                        "price",
                        property.getPrice() != null ?
                                property.getPrice() : 0.0));
                doc.add(new StoredField(
                        "price_stored",
                        property.getPrice() != null ?
                                property.getPrice() : 0.0));
                doc.add(new DoubleDocValuesField(
                        "price_sort",
                        property.getPrice() != null ?
                                property.getPrice() : 0.0));

                writer.addDocument(doc);
            }
        }

        long endTime = System.currentTimeMillis();
        log.info("Lucene index built in {} seconds",
                (endTime - startTime) / 1000);
    }

    @Override
    public List<Property> search(String queryStr)
            throws Exception {
        // Step 1 - Search Lucene index
        List<Long> ids = executeSearch(
                buildFullTextQuery(queryStr),
                null,
                100);
        // Step 2 - Fetch full details from DB
        return propertyRepository.findByIds(ids);
    }

    @Override
    public List<Property> searchByCity(
            String queryStr, String city)
            throws Exception {
        BooleanQuery.Builder builder =
                new BooleanQuery.Builder();
        builder.add(
                buildFullTextQuery(queryStr),
                BooleanClause.Occur.MUST);
        builder.add(
                new TermQuery(new Term("city", city)),
                BooleanClause.Occur.MUST);
        List<Long> ids = executeSearch(
                builder.build(), null, 100);
        return propertyRepository.findByIds(ids);
    }

    @Override
    public List<Property> searchByPriceRange(
            String queryStr,
            Double minPrice,
            Double maxPrice) throws Exception {
        BooleanQuery.Builder builder =
                new BooleanQuery.Builder();
        builder.add(
                buildFullTextQuery(queryStr),
                BooleanClause.Occur.MUST);
        builder.add(
                DoublePoint.newRangeQuery(
                        "price", minPrice, maxPrice),
                BooleanClause.Occur.MUST);
        List<Long> ids = executeSearch(
                builder.build(), null, 100);
        return propertyRepository.findByIds(ids);
    }

    @Override
    public List<Property> searchSortedByPrice(
            String queryStr) throws Exception {
        Sort sort = new Sort(
                new SortField(
                        "price_sort",
                        SortField.Type.DOUBLE));
        List<Long> ids = executeSearch(
                buildFullTextQuery(queryStr),
                sort,
                100);
        return propertyRepository.findByIds(ids);
    }

    private List<Long> executeSearch(
            Query query, Sort sort, int limit)
            throws IOException {
        List<Long> ids = new ArrayList<>();

        try (DirectoryReader reader =
                     DirectoryReader.open(directory)) {
            IndexSearcher searcher =
                    new IndexSearcher(reader);

            TopDocs topDocs = sort != null
                    ? searcher.search(query, limit, sort)
                    : searcher.search(query, limit);

            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                Document doc = searcher
                        .storedFields()
                        .document(scoreDoc.doc);
                ids.add(doc.getField("id")
                        .numericValue().longValue());
            }
        }
        return ids;
    }

    private Query buildFullTextQuery(String queryStr)
            throws Exception {
        BooleanQuery.Builder builder =
                new BooleanQuery.Builder();

        QueryParser titleParser =
                new QueryParser("title", analyzer);
        QueryParser descParser =
                new QueryParser("description", analyzer);
        QueryParser cityParser =
                new QueryParser("city", analyzer);

        builder.add(
                titleParser.parse(queryStr),
                BooleanClause.Occur.SHOULD);
        builder.add(
                descParser.parse(queryStr),
                BooleanClause.Occur.SHOULD);
        builder.add(
                cityParser.parse(queryStr),
                BooleanClause.Occur.SHOULD);

        return builder.build();
    }
    public void rebuildIndex() throws IOException {
        log.info("Rebuilding Lucene index...");
        buildIndex();
    }

}