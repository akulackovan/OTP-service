package org.otp.service;

import org.otp.dao.UserDao;
import org.otp.exception.UserException;
import org.otp.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserDao userDao;


    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public void deleteUser(Long id) {
        if (userDao.deleteById(id) == 0) {
            throw new UserException.ErrorWithDeleteUser();
        }
    }

}
