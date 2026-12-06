package dev.practicetest.fleet.model;

public record IngestResult(boolean accepted, String reason, long latestSequence) {}
