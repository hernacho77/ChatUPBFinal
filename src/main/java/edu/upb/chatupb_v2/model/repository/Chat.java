package edu.upb.chatupb_v2.model.repository;


import lombok.*;

import java.io.Serializable;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Chat implements Serializable , Model{

    public static final class Column{
        public static final String ID= "id";
        public static final String CONTACT1 = "contact_1";
        public static final String CONTACT2 = "contact_2";
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }
    private long id;
    private String CONTACT1;
    private String CONTACT2;

}
