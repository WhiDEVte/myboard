package org.iclass.myboard.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserAccountDto {
    private String userid;
    private String username;
    private String password;
    private LocalDate birth;
    private String gender;
    private String email;
    private LocalDate regDate;
}
