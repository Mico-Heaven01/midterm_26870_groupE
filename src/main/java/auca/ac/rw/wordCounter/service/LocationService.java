package auca.ac.rw.wordCounter.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import auca.ac.rw.wordCounter.domain.ELocationType;
import auca.ac.rw.wordCounter.domain.Location;
import auca.ac.rw.wordCounter.repository.LocationRepository;

@Service
public class LocationService {
    
    @Autowired
    private LocationRepository locationRepository;

    public String saveChildLocation(Location location, String parentId) {
        // Complex validation logic from blueprint
        if (parentId != null && !parentId.isEmpty()) {
            try {
                UUID parentUUID = UUID.fromString(parentId);
                Optional<Location> parentLocation = locationRepository.findById(parentUUID);
                
                if (!parentLocation.isPresent()) {
                    return "Parent location not found.";
                }
                location.setParent(parentLocation.get());
            } catch (IllegalArgumentException e) {
                return "Invalid parent ID format.";
            }
        } else {
            // If parentId is not provided, parent is required for non-province locations
            if (location.getType() != ELocationType.PROVINCE) {
                return "Parent location is required for non-province locations.";
            }
        }

        // Check if location code already exists
        Boolean codeExists = locationRepository.existsByCode(location.getCode());
        if (codeExists) {
            return "Location with this code already exists.";
        }

        locationRepository.save(location);
        return "Location saved successfully.";
    }

    public Location getLocationById(UUID id) {
        return locationRepository.findById(id).orElse(null);
    }

    public Location getLocationByCode(String code) {
        return locationRepository.findByCode(code).orElse(null);
    }

    public Location getProvinceByCode(String provinceCode) {
        return locationRepository.findProvinceByCode(provinceCode).orElse(null);
    }

    public Location getProvinceByName(String provinceName) {
        return locationRepository.findProvinceByName(provinceName).orElse(null);
    }

    // Helper method to validate village location
    public boolean isValidVillageLocation(UUID locationId) {
        Optional<Location> location = locationRepository.findById(locationId);
        if (!location.isPresent()) {
            return false;
        }
        return location.get().getType() == ELocationType.VILLAGE;
    }

    // Helper method to get province from village
    public Location getProvinceFromVillage(UUID villageId) {
        Optional<Location> village = locationRepository.findById(villageId);
        if (!village.isPresent() || village.get().getType() != ELocationType.VILLAGE) {
            return null;
        }
        
        Location current = village.get();
        while (current.getParent() != null) {
            current = current.getParent();
        }
        return current.getType() == ELocationType.PROVINCE ? current : null;
    }
}
