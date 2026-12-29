package com.example.MiniBank.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PaginationResponse<T>{
     List<T> content;
     int Currentpage;
     int Totalpage;
     long TotalItems;
     boolean hasNext;
     boolean hasPrevious;
    String NextUrl;
     String PreviousUrl;

}
