using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.Search;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Mapping
{
    public class SearchMappingProfile : Profile
    {
        public SearchMappingProfile()
        {
            // Ova linija rešava tvoj Exception:
            CreateMap<University, SearchOptionDto>()
                .ForMember(dest => dest.Id, opt => opt.MapFrom(src => src.Id.ToString()))
                .ForMember(dest => dest.Name, opt => opt.MapFrom(src => src.Name));

            // Dodaj odmah i za ostale entitete da ne bi pucalo kasnije
            CreateMap<Faculty, SearchOptionDto>()
                .ForMember(dest => dest.Id, opt => opt.MapFrom(src => src.Id.ToString()))
                .ForMember(dest => dest.Name, opt => opt.MapFrom(src => src.Name));

            // Ako StudyProgram i StudyYear imaju Id i Name:
            CreateMap<StudyProgram, SearchOptionDto>()
                .ForMember(dest => dest.Id, opt => opt.MapFrom(src => src.Id.ToString()))
                .ForMember(dest => dest.Name, opt => opt.MapFrom(src => src.Name));
        }
    }
}
