package com.smartagri.service;
import com.smartagri.model.FarmEquipment;
import com.smartagri.repo.FarmEquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class EquipmentService {
    private final FarmEquipmentRepository equipment;
    public EquipmentService(FarmEquipmentRepository equipment){this.equipment=equipment;}
    @Transactional(readOnly=true)
    public List<FarmEquipment> list(FarmEquipment.Status status){return status==null?equipment.findAllByOrderByAssetCodeAsc():equipment.findByStatusOrderByAssetCodeAsc(status);}
    @Transactional(readOnly=true)
    public FarmEquipment find(Long id){return equipment.findById(id).orElseThrow();}
    @Transactional
    public FarmEquipment save(Long id,String code,String name,String location,FarmEquipment.Status status){
        code=InputRules.required(code,"Asset code").toUpperCase(Locale.ROOT);
        if(!code.matches("[A-Z0-9][A-Z0-9_-]{0,39}")) throw new IllegalArgumentException("Invalid asset code");
        name=InputRules.required(name,"Equipment name");location=InputRules.optional(location,"Location");
        if(status==null) throw new IllegalArgumentException("Choose a status");
        if(id==null){
            if(equipment.existsByAssetCode(code)) throw new IllegalArgumentException("Asset code already exists");
            return equipment.save(new FarmEquipment(code,name,location,status));
        }
        var existing=find(id);
        if(!existing.getAssetCode().equals(code)) throw new IllegalArgumentException("Asset code cannot be changed");
        existing.revise(name,location,status);return existing;
    }
}
