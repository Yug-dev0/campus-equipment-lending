package edu.sst.campusequipmentlending.dto;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import org.springframework.data.domain.Page;

import java.util.List;

public class LendingDeskProfilePageResponse {

    private List<LendingDeskProfileResponse> content;
    private Integer page;
    private Integer size;
    private Long totalElements;
    private Integer totalPages;
    private Boolean first;
    private Boolean last;

    public LendingDeskProfilePageResponse() {}

    public static LendingDeskProfilePageResponse from(Page<LendingDeskProfile> pageData) {
        LendingDeskProfilePageResponse dto = new LendingDeskProfilePageResponse();
        dto.setContent(pageData.getContent().stream().map(LendingDeskProfileResponse::from).toList());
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

    public List<LendingDeskProfileResponse> getContent() { return content; }
    public void setContent(List<LendingDeskProfileResponse> content) { this.content = content; }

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
