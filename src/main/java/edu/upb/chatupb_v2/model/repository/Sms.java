package edu.upb.chatupb_v2.model.repository;

import lombok.*;

import java.io.Serializable;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Sms implements Serializable, Model {


    public static final class Column{
        public static final String ID= "id";
        public static final String CHATID ="chat_id";
        public static final String SENDERID ="sender_id";
    }

    @Override
    public void setId(long id) {
        this.id = id;
    }
    private long id;
    private String CHATID;
    private String SENDERID;

}

