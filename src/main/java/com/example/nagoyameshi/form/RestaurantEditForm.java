package com.example.nagoyameshi.form;

import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestaurantEditForm {
    @NotNull
    private Integer id;

    @NotBlank(message = "店舗名を入力してください。")
    private String name;

    private MultipartFile imageFile;

    @NotBlank(message = "説明を入力してください。")
    private String description;

    @NotNull(message = "最低予算を入力してください。")
    @Min(value = 0, message = "0円以上で入力してください。")
    private Integer lowestPrice;

    @NotNull(message = "最高予算を入力してください。")
    @Min(value = 0, message = "0円以上で入力してください。")
    private Integer highestPrice;

    @NotBlank(message = "郵便番号を入力してください。")
    private String postalCode;

    @NotBlank(message = "住所を入力してください。")
    private String address;

    @NotNull(message = "開店時間を選択してください。")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime openingTime;

    @NotNull(message = "閉店時間を選択してください。")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime closingTime;

    @NotNull(message = "座席数を入力してください。")
    @Min(value = 1, message = "1席以上で入力してください。")
    private Integer seatingCapacity;

    @NotNull(message = "カテゴリを選択してください。")
    private Integer categoryId;
}
