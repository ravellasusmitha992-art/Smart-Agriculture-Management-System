package com.smartagri.service;
import com.smartagri.model.Supplier;
import com.smartagri.repo.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;

@Service
public class SupplierService {
    private final SupplierRepository suppliers;
    public SupplierService(SupplierRepository suppliers){this.suppliers=suppliers;}
    @Transactional(readOnly=true)
    public List<Supplier> list(String search){
        String query=InputRules.optional(search,"Search");
        return query.isEmpty()?suppliers.findAllByOrderByCodeAsc():suppliers.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrderByCodeAsc(query,query);
    }
    @Transactional(readOnly=true)
    public Supplier find(Long id){return suppliers.findById(id).orElseThrow();}
    @Transactional
    public Supplier save(Long id,String code,String name,String contact,String phone,String email){
        code=InputRules.required(code,"Supplier code").toUpperCase(Locale.ROOT);
        if(!code.matches("[A-Z0-9][A-Z0-9_-]{0,39}")) throw new IllegalArgumentException("Invalid supplier code");
        name=InputRules.required(name,"Supplier name");contact=InputRules.optional(contact,"Contact name");
        phone=InputRules.optional(phone,"Phone");email=InputRules.email(email);
        if(id==null){
            if(suppliers.existsByCode(code)) throw new IllegalArgumentException("Supplier code already exists");
            return suppliers.save(new Supplier(code,name,contact,phone,email));
        }
        var supplier=find(id);
        if(!supplier.getCode().equals(code)) throw new IllegalArgumentException("Supplier code cannot be changed");
        supplier.revise(name,contact,phone,email);return supplier;
    }
}
