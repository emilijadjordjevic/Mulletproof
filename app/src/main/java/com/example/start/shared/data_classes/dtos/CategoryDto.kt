package com.example.start.shared.data_classes.dtos

data class CategoryDto(
    val id: Int,
    val name: String,
    val options: List<OptionDto> = emptyList()
)
