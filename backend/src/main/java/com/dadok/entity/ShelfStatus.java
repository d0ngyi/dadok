package com.dadok.entity;

// 내 책의 상태. 책 한 권은 이 셋 중 하나만 가진다 (예전에는 책장/읽고 싶은 책/완독이 따로 저장돼서 어긋나곤 했다)
public enum ShelfStatus {
    WISH,     // 읽고 싶음
    READING,  // 읽는 중
    FINISHED  // 완독
}
