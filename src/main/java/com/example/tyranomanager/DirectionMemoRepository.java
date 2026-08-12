package com.example.tyranomanager;

import org.springframework.data.jpa.repository.*;

import java.util.List;

public interface DirectionMemoRepository extends JpaRepository<DirectionMemo, Long> {

    List<DirectionMemo> findByTag(String tag);
}
