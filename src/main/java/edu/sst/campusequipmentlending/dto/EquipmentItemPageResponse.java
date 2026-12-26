package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import org.springframework.data.domain.Page;

import java.util.List;

public class EquipmentItemPageResponse {

    private List<EquipmentItemResponse> content;
    private Integer page;
    private Integer size;
    private Long totalElements;
    private Integer totalPages;
    private Boolean first;
    private Boolean last;

    public EquipmentItemPageResponse() {}

    public static EquipmentItemPageResponse from(Page<EquipmentItem> pageData) {
        EquipmentItemPageResponse dto = new EquipmentItemPageResponse();
        dto.setContent(pageData.getContent().stream().map(EquipmentItemResponse::from).toList());
        dto.setPage(pageData.getNumber());
        dto.setSize(pageData.getSize());
        dto.setTotalElements(pageData.getTotalElements());
        dto.setTotalPages(pageData.getTotalPages());
        if (pageData.getTotalElements() == 0) {
            dto.setFirst(true);
            dto.setLast(true);
        } else {
            dto.setFirst(pageData.isFirst());
            dto.setLast(pageData.isLast());
        }
        return dto;
    }

    public List<EquipmentItemResponse> getContent() { return content; }
    public void setContent(List<EquipmentItemResponse> content) { this.content = content; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getSize() { return size; }
    public void setSize(Integer size) { this.size = size; }

    public Long getTotalElements() { return totalElements; }
    public void setTotalElements(Long totalElements) { this.totalElements = totalElements; }

    public Integer getTotalPages() { return totalPages; }
    public void setTotalPages(Integer totalPages) { this.totalPages = totalPages; }

    public Boolean getFirst() { return first; }
    public void setFirst(Boolean first) { this.first = first; }

    public Boolean getLast() { return last; }
    public void setLast(Boolean last) { this.last = last; }
}
