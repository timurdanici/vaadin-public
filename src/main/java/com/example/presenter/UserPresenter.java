package com.example.presenter;


import com.example.service.UserService;
import com.example.ui.view.UsersView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserPresenter {

    private final UserService userService;
    private UsersView usersView;


    public UserPresenter(UserService userService) {
        this.userService = userService;
    }


    public void setView(){

    }

}
