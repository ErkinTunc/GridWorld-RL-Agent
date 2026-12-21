package org.gridworld.benchmark;

import org.gridworld.search.SearchResult;

public record Measurement(SearchResult result,long medianNanos) {
}