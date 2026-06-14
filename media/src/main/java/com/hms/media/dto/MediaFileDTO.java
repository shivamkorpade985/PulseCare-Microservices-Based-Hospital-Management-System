package com.hms.media.dto;


import com.hms.media.entity.MediaFile;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MediaFileDTO {

    private Long id;
    private String name;
    private String type;
    private Long size;
    //private byte[] data;
    //private String storage; //DB, S3, GC, AC

    MediaFile toEntity(){
        return new MediaFile(
                this.id,
                this.name,
                this.type,
                this.size,
                null, //data is not included in DTO for security and performance reasons
                null, //storage is not included in DTO for simplicity, can be handled separately
                null //createdAt is handled by the database
        );
    }

}