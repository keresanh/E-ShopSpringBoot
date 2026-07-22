package ear.semestralni_projekt.ear_semestralka.security;

import ear.semestralni_projekt.ear_semestralka.dao.UserDao;
import ear.semestralni_projekt.ear_semestralka.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    private final UserDao userDao;

    @Autowired
    public UserDetailsService(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        final User user = userDao.findByLogin(login);
        if (user == null) {
            throw new UsernameNotFoundException("User with username " + login + " not found.");
        }
        return new UserDetailsImpl(user);
    }
}