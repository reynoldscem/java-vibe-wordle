package com.example.wordle;

/** One scored letter, serialized to the client as {"letter":"c","mark":"HIT"}. */
public record Tile(String letter, Mark mark) {}
