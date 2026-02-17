package iesmm.pmdm.pmdm_t4_users;

import java.io.Serializable;



public class User implements Serializable {
    public String name, password, email, phone, address;

    public User(String[] data) {
        this.name = data[0];
        this.password = data[1];
        this.email = data[2];
        this.phone = data[3];
        this.address = data[4];
    }
}