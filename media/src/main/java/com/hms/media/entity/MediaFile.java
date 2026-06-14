package com.hms.media.entity;

import com.hms.media.dto.MediaFileDTO;
import com.hms.media.enums.Storage;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
public class MediaFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String type;
    private Long size;

    @Lob
    private byte[] data;

    @Enumerated(EnumType.STRING)
    private Storage storage; //Default to DB, can be S3, GC, AC

    @CreationTimestamp
    private LocalDateTime createdAt;

    //Adapter pattern can be used to handle different storage types (DB, S3, GC, AC) without changing the entity structure

    public MediaFileDTO toDTO(){
        return new MediaFileDTO(
                this.id,
                this.name,
                this.type,
                this.size
        );
    }
}
