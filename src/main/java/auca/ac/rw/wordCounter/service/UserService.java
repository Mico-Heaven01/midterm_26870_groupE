package auca.ac.rw.wordCounter.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import auca.ac.rw.wordCounter.domain.Location;
import auca.ac.rw.wordCounter.domain.User;
import auca.ac.rw.wordCounter.repository.UserRepository;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LocationService locationService;

    public String saveUser(User user) {
        Boolean checkUser = userRepository.existsByEmail(user.getEmail());
        if (checkUser) {
            return "User with this email already exists.";
        }

        // Validate that user has a location and it must be a village
        if (user.getLocation() == null) {
            return "User location is required.";
        }

        if (!locationService.isValidVillageLocation(user.getLocation().getId())) {
            return "User location must be a VILLAGE level location.";
        }

        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);
        return "User saved successfully.";
    }

    public List<User> retrieveUsersByProvinceCode(String provinceCode) {
        Location province = locationService.getProvinceByCode(provinceCode);
        if (province == null) {
            return null;
        }
        return userRepository.findUsersByProvinceViaHierarchy(province.getId());
    }

    public List<User> retrieveUsersByProvinceName(String provinceName) {
        Location province = locationService.getProvinceByName(provinceName);
        if (province == null) {
            return null;
        }
        return userRepository.findUsersByProvinceViaHierarchy(province.getId());
    }
}

