package com.smartagri.service;
import com.smartagri.model.FarmField;
import com.smartagri.repo.FarmFieldRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FarmFieldService {
    private final FarmFieldRepository fields;
    public FarmFieldService(FarmFieldRepository fields){this.fields=fields;}

    @Transactional(readOnly=true)
    public List<FarmField> list(String search){
        String query=InputRules.optional(search,"Search");
        return query.isEmpty()?fields.findAllByOrderByCodeAsc():
            fields.findByNameContainingIgnoreCaseOrCodeContainingIgnoreCaseOrderByCodeAsc(query,query);
    }
    @Transactional(readOnly=true)
    public FarmField find(Long id){return fields.findById(id).orElseThrow();}

    @Transactional(readOnly=true)
    public List<FarmField> list(String search,boolean archived){
        return list(search).stream().filter(field->field.isArchived()==archived).toList();
    }
    @Transactional
    public void setArchived(Long id,boolean archived){
        var field=find(id);
        if(archived) field.archive(); else field.restore();
    }
    @Transactional
    public FarmField create(FieldInput input){
        if(fields.existsByCode(input.code())) throw new IllegalArgumentException("Field code is already registered");
        return fields.save(new FarmField(input.code(),input.name(),input.location(),input.areaHectares(),input.notes()));
    }
    @Transactional
    public FarmField update(Long id,FieldInput input){
        var field=find(id);
        if(!field.getCode().equals(input.code())) throw new IllegalArgumentException("Field code cannot be changed");
        field.revise(input.name(),input.location(),input.areaHectares(),input.notes());
        return field;
    }
}
