package com.catalogue.service;

import com.catalogue.dto.SearchRequest;
import com.catalogue.search.ProductDocument;
import com.catalogue.search.ProductSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import co.elastic.clients.json.JsonData;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final ElasticsearchOperations elasticsearchOperations;
    private final ProductSearchRepository productSearchRepository;

    public List<ProductDocument> search(SearchRequest request) {
        BoolQuery.Builder boolBuilder = new BoolQuery.Builder();

        if (request.getQuery() != null && !request.getQuery().isBlank()) {
            boolBuilder.must(Query.of(q -> q
                    .multiMatch(MultiMatchQuery.of(mm -> mm
                            .query(request.getQuery())
                            .fields("name^3", "description^2", "sku", "categoryName",
                                    "attributes.name", "attributes.value")
                            .fuzziness("AUTO")
                    ))
            ));
        } else {
            boolBuilder.must(Query.of(q -> q.matchAll(MatchAllQuery.of(m -> m))));
        }

        if (request.getCategory() != null && !request.getCategory().isBlank()) {
            boolBuilder.filter(Query.of(q -> q
                    .term(TermQuery.of(t -> t
                            .field("categoryCode")
                            .value(request.getCategory())
                    ))
            ));
        }

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            boolBuilder.filter(Query.of(q -> q
                    .term(TermQuery.of(t -> t
                            .field("status")
                            .value(request.getStatus())
                    ))
            ));
        }

        if (request.getMinPrice() != null || request.getMaxPrice() != null) {
            boolBuilder.filter(Query.of(q -> q
                    .range(RangeQuery.of(r -> {
                        r.field("price");
                        if (request.getMinPrice() != null)
                            r.gte(JsonData.of(request.getMinPrice().doubleValue()));
                        if (request.getMaxPrice() != null)
                            r.lte(JsonData.of(request.getMaxPrice().doubleValue()));
                        return r;
                    }))
            ));
        }

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.bool(boolBuilder.build())))
                .withMaxResults(request.getSize() > 0 ? request.getSize() : 20)
                .build();

        SearchHits<ProductDocument> hits = elasticsearchOperations.search(query, ProductDocument.class);

        return hits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    public List<ProductDocument> suggest(String prefix) {
        // Every typed word must appear somewhere (start OR middle of a word) in name, category, SKU or an attribute value (brand, colour...).
        BoolQuery.Builder all = new BoolQuery.Builder();
        for (String raw : prefix.trim().toLowerCase().split("\\s+")) {
            if (raw.isEmpty()) continue;
            String pattern = "*" + raw.replace("\\", "\\\\").replace("*", "\\*").replace("?", "\\?") + "*";
            all.must(Query.of(q -> q.bool(w -> w
                    .should(sh -> sh.wildcard(wc -> wc.field("name").value(pattern).caseInsensitive(true)))
                    .should(sh -> sh.wildcard(wc -> wc.field("categoryName").value(pattern).caseInsensitive(true)))
                    .should(sh -> sh.wildcard(wc -> wc.field("sku").value(pattern).caseInsensitive(true)))
                    .should(sh -> sh.nested(n -> n.path("attributes").query(nq -> nq.wildcard(wc -> wc
                            .field("attributes.value").value(pattern).caseInsensitive(true)))))
                    .minimumShouldMatch("1"))));
        }

        NativeQuery query = NativeQuery.builder()
                .withQuery(Query.of(q -> q.bool(all.build())))
                .withMaxResults(10)
                .build();

        SearchHits<ProductDocument> hits = elasticsearchOperations.search(query, ProductDocument.class);

        return hits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }
}
