package com.training.controller;

import com.training.model.*;
import com.training.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.*;
import java.util.stream.Collectors;
@Controller
public class DashboardController {

    private final ProjectService projectService;
    private final TeamService teamService;
    private final StudentService studentService;
    private final AttendanceService attendanceService;
    private final TeacherService teacherService;
    private final AnnouncementService announcementService;

    public DashboardController(ProjectService projectService, TeamService teamService,
                               StudentService studentService, AttendanceService attendanceService,
                               TeacherService teacherService, AnnouncementService announcementService) {
        this.projectService = projectService;
        this.teamService = teamService;
        this.studentService = studentService;
        this.attendanceService = attendanceService;
        this.teacherService = teacherService;
        this.announcementService = announcementService;
    }

    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("loginRole") != null;
    }

    private boolean isTeacher(HttpSession session) {
        return "teacher".equals(session.getAttribute("loginRole"));
    }

    private boolean isStudent(HttpSession session) {
        return "student".equals(session.getAttribute("loginRole"));
    }

    private String redirectToLogin() {
        return "redirect:/login";
    }

    private void populateCommonData(Model model, HttpSession session) {
        String loginRole = (String) session.getAttribute("loginRole");
        model.addAttribute("loginRole", loginRole);

        Teacher teacher = (Teacher) session.getAttribute("teacher");
        Student student = (Student) session.getAttribute("student");
        model.addAttribute("teacher", teacher);
        model.addAttribute("student", student);

        String displayName = "";
        if (teacher != null) {
            displayName = teacher.getTeaName();
        } else if (student != null) {
            displayName = student.getStuName();
        }
        model.addAttribute("displayName", displayName);

        try {
            model.addAttribute("projects", projectService.getAllProjects());
        } catch (Exception e) {
            model.addAttribute("projects", new ArrayList<>());
        }
        try {
            model.addAttribute("teams", teamService.getAllTeams());
        } catch (Exception e) {
            model.addAttribute("teams", new ArrayList<>());
        }
        try {
            model.addAttribute("students", studentService.getAllStudents());
        } catch (Exception e) {
            model.addAttribute("students", new ArrayList<>());
        }
        try {
            model.addAttribute("teachers", teacherService.getAllTeachers());
        } catch (Exception e) {
            model.addAttribute("teachers", new ArrayList<>());
        }
        try {
            model.addAttribute("attendanceRecords", attendanceService.getAllAttendance());
        } catch (Exception e) {
            model.addAttribute("attendanceRecords", new ArrayList<>());
        }
        model.addAttribute("selectedStuId", "");
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String role,
                          @RequestParam String userId,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes redirectAttrs) {
        try {
            if ("teacher".equals(role)) {
                if (teacherService.authenticate(userId, password)) {
                    Teacher teacher = teacherService.getTeacherById(userId);
                    session.setAttribute("loginRole", "teacher");
                    session.setAttribute("teacher", teacher);
                    redirectAttrs.addFlashAttribute("success", "🟢 教师登录成功！欢迎，" + teacher.getTeaName());
                    return "redirect:/project";
                } else {
                    redirectAttrs.addFlashAttribute("error", "🔴 工号或密码错误");
                    return "redirect:/login";
                }
            } else if ("student".equals(role)) {
                if (studentService.authenticate(userId, password)) {
                    Student student = studentService.getStudentById(userId);
                    session.setAttribute("loginRole", "student");
                    session.setAttribute("student", student);
                    redirectAttrs.addFlashAttribute("success", "🟢 学生登录成功！欢迎，" + student.getStuName());
                    return "redirect:/selection";
                } else {
                    redirectAttrs.addFlashAttribute("error", "🔴 学号或密码错误");
                    return "redirect:/login";
                }
            } else {
                redirectAttrs.addFlashAttribute("error", "🔴 无效的角色");
                return "redirect:/login";
            }
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "🔴 登录失败: " + e.getMessage());
            return "redirect:/login";
        }
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String role,
                             @RequestParam String userId,
                             @RequestParam String name,
                             @RequestParam(required = false) String title,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             RedirectAttributes redirectAttrs) {
        try {
            if (!password.equals(confirmPassword)) {
                redirectAttrs.addFlashAttribute("error", "🔴 两次输入的密码不一致");
                return "redirect:/login";
            }
            if (password.length() < 4) {
                redirectAttrs.addFlashAttribute("error", "🔴 密码长度不能少于4位");
                return "redirect:/login";
            }

            if ("teacher".equals(role)) {
                if (teacherService.existsTeacher(userId)) {
                    redirectAttrs.addFlashAttribute("error", "🔴 该工号已注册");
                    return "redirect:/login";
                }
                teacherService.saveOrUpdateTeacher(userId, name, title, password);
                redirectAttrs.addFlashAttribute("success", "🟢 教师注册成功！请登录");
            } else if ("student".equals(role)) {
                if (studentService.existsStudent(userId)) {
                    redirectAttrs.addFlashAttribute("error", "🔴 该学号已注册");
                    return "redirect:/login";
                }
                studentService.saveOrUpdateStudent(userId, name, password);
                redirectAttrs.addFlashAttribute("success", "🟢 学生注册成功！请登录");
            } else {
                redirectAttrs.addFlashAttribute("error", "🔴 无效的角色");
                return "redirect:/login";
            }
            return "redirect:/login";
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "🔴 注册失败: " + e.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttrs) {
        session.invalidate();
        redirectAttrs.addFlashAttribute("success", "🟢 已退出登录");
        return "redirect:/login";
    }

    @GetMapping("/")
    public String index(HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        if (isTeacher(session)) {
            return "redirect:/project";
        } else {
            return "redirect:/selection";
        }
    }

    @GetMapping("/project")
    public String project(Model model, HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        if (!isTeacher(session)) {
            return "redirect:/selection";
        }
        model.addAttribute("activePanel", "project");
        populateCommonData(model, session);
        return "index";
    }

    @GetMapping("/selection")
    public String selection(Model model, HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        if (isTeacher(session)) {
            return "redirect:/project";
        }
        model.addAttribute("activePanel", "selection");
        populateCommonData(model, session);

        Student student = (Student) session.getAttribute("student");
        if (student != null && student.getTeamId() != null) {
            Team currentTeam = teamService.getTeamById(student.getTeamId());
            model.addAttribute("currentTeam", currentTeam);
            
            List<Student> teamMembers = teamService.getTeamMembers(student.getTeamId());
            model.addAttribute("teamMembers", teamMembers);
            
            if (currentTeam != null && currentTeam.getProjId() != null) {
                ProjectTitle currentTeamProject = projectService.getProjectById(currentTeam.getProjId());
                model.addAttribute("currentTeamProject", currentTeamProject);
                
                if (currentTeamProject != null && currentTeamProject.getTeaId() != null) {
                    Teacher currentTeamTeacher = teacherService.getTeacherById(currentTeamProject.getTeaId());
                    model.addAttribute("currentTeamTeacher", currentTeamTeacher);
                }
            }
        }

        return "index";
    }

    @GetMapping("/project-bank")
    public String projectBank(Model model, HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        if (isTeacher(session)) {
            return "redirect:/project";
        }
        model.addAttribute("activePanel", "projectBank");
        populateCommonData(model, session);
        return "index";
    }

    // ================= 教师端：团队进度总览（仅显示当前教师指导的团队） =================
    @GetMapping("/team-progress")
    public String teamProgress(Model model, HttpSession session) {
        if (!isLoggedIn(session) || !isTeacher(session)) {
            return redirectToLogin();
        }
        model.addAttribute("activePanel", "teamprogress");
        populateCommonData(model, session); // 加载公共数据，但我们会覆盖团队列表

        Teacher teacher = (Teacher) session.getAttribute("teacher");
        String teaId = teacher.getTeaId();

        // 获取所有团队和所有课题
        List<Team> allTeams = teamService.getAllTeams();
        List<ProjectTitle> allProjects = projectService.getAllProjects();
        Map<Integer, ProjectTitle> projectMap = allProjects.stream()
                .collect(Collectors.toMap(ProjectTitle::getProjId, p -> p));

        // 过滤出当前教师指导的团队（课题的teaId等于当前教师）
        List<Team> filteredTeams = allTeams.stream()
                .filter(team -> {
                    Integer projId = team.getProjId();
                    if (projId == null) {
                        return false; // 未选题的团队不显示
                    }
                    ProjectTitle proj = projectMap.get(projId);
                    return proj != null && teaId.equals(proj.getTeaId());
                })
                .collect(Collectors.toList());

        // 统计每个团队的成员数（全局统计，不影响过滤）
        List<Student> allStudents = studentService.getAllStudents();
        Map<Integer, Integer> memberCountMap = allStudents.stream()
                .filter(s -> s.getTeamId() != null)
                .collect(Collectors.groupingBy(Student::getTeamId, Collectors.summingInt(e -> 1)));

        // 构建团队摘要列表
        List<Map<String, Object>> teamSummaryList = new ArrayList<>();
        for (Team team : filteredTeams) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("teamId", team.getTeamId());
            item.put("teamName", team.getTeamName());
            ProjectTitle proj = projectMap.get(team.getProjId());
            item.put("projName", (proj != null) ? proj.getProjName() : "未选题");
            // 获取教师姓名（可选）
            String teacherName = "无";
            if (proj != null && proj.getTeaId() != null) {
                try {
                    Teacher t = teacherService.getTeacherById(proj.getTeaId());
                    if (t != null) teacherName = t.getTeaName();
                } catch (Exception ignored) {}
            }
            item.put("teacherName", teacherName);
            item.put("memberCount", memberCountMap.getOrDefault(team.getTeamId(), 0));
            teamSummaryList.add(item);
        }

        teamSummaryList.sort(Comparator.comparing(m -> (String) m.get("teamName")));
        model.addAttribute("teamSummaryList", teamSummaryList);

        return "index";
    }

    // ================= 团队详情（教师只能查看自己指导的团队） =================
    @GetMapping("/team/{teamId}")
    public String teamDetail(@PathVariable int teamId, Model model, HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }

        Team team = teamService.getTeamById(teamId);
        if (team == null) {
            return "redirect:/selection";
        }

        // 权限检查：如果是教师，只能查看自己指导的团队
        if (isTeacher(session)) {
            Teacher teacher = (Teacher) session.getAttribute("teacher");
            String teaId = teacher.getTeaId();
            Integer projId = team.getProjId();
            if (projId == null) {
                // 未选题的团队，教师无权查看
                return "redirect:/team-progress";
            }
            ProjectTitle proj = projectService.getProjectById(projId);
            if (proj == null || !teaId.equals(proj.getTeaId())) {
                return "redirect:/team-progress";
            }
        }

        // 获取团队成员
        List<Student> members = studentService.getStudentsByTeamId(teamId);
        model.addAttribute("team", team);
        model.addAttribute("teamMembers", members);
        model.addAttribute("activePanel", "selection");

        ProjectTitle project = null;
        if (team.getProjId() != null) {
            project = projectService.getProjectById(team.getProjId());
        }
        model.addAttribute("teamProject", project);

        if (isTeacher(session)) {
            // 日志历史
            List<Map<String, Object>> logs = new ArrayList<>();
            for (Student stu : members) {
                List<DevLogHistory> history = attendanceService.getDevLogHistoryByStudent(stu.getStuId());
                for (DevLogHistory h : history) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("stuId", stu.getStuId());
                    item.put("stuName", stu.getStuName());
                    item.put("submitTime", h.getSubmitTime());
                    item.put("devLog", h.getDevLog() != null ? h.getDevLog() : "-");
                    item.put("filePath", h.getFilePath() != null ? h.getFilePath() : "-");
                    logs.add(item);
                }
            }
            logs.sort((a, b) -> {
                Date da = (Date) a.get("submitTime");
                Date db = (Date) b.get("submitTime");
                if (da == null && db == null) return 0;
                if (da == null) return 1;
                if (db == null) return -1;
                return db.compareTo(da);
            });
            model.addAttribute("logs", logs);

            // 签到记录
            List<Map<String, Object>> attendances = new ArrayList<>();
            for (Student stu : members) {
                List<AttendanceRecord> records = attendanceService.getAttendanceByStudent(stu.getStuId());
                for (AttendanceRecord rec : records) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("stuId", stu.getStuId());
                    item.put("stuName", stu.getStuName());
                    item.put("recordDate", rec.getRecordDate());
                    item.put("signStatus", rec.getSignStatusText());
                    attendances.add(item);
                }
            }
            attendances.sort((a, b) -> {
                Date da = (Date) a.get("recordDate");
                Date db = (Date) b.get("recordDate");
                if (da == null && db == null) return 0;
                if (da == null) return 1;
                if (db == null) return -1;
                return db.compareTo(da);
            });
            model.addAttribute("attendances", attendances);
        }

        populateCommonData(model, session);
        return "team-detail";
    }

    // ================= 创建队伍 =================
    @PostMapping("/team/create")
    public String createTeam(@RequestParam String leaderId,
                             @RequestParam String teamName,
                             HttpSession session,
                             RedirectAttributes redirectAttrs) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        try {
            int teamId = teamService.createTeam(teamName, leaderId);
            if (isStudent(session)) {
                Student student = (Student) session.getAttribute("student");
                if (student.getStuId().equals(leaderId)) {
                    student.setTeamId(teamId);
                    student.setIsLeader("1");
                    session.setAttribute("student", student);
                }
            }
            redirectAttrs.addFlashAttribute("success", "🟢 团队组建成功！Team ID: " + teamId);
        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", "❌ " + e.getMessage());
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "❌ 组队失败：" + e.getMessage());
        }
        return "redirect:/selection";
    }

    // ================= 加入队伍 =================
    @PostMapping("/team/join")
    public String joinTeam(@RequestParam int teamId,
                           @RequestParam String stuId,
                           HttpSession session,
                           RedirectAttributes redirectAttrs) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        try {
            teamService.joinTeam(teamId, stuId);
            if (isStudent(session)) {
                Student student = (Student) session.getAttribute("student");
                if (student.getStuId().equals(stuId)) {
                    student.setTeamId(teamId);
                    student.setIsLeader("0");
                    session.setAttribute("student", student);
                }
            }
            redirectAttrs.addFlashAttribute("success", "🟢 成功加入队伍！");
        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", "❌ " + e.getMessage());
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "❌ 加入失败：" + e.getMessage());
        }
        return "redirect:/selection";
    }

    // ================= 退出队伍 =================
    @PostMapping("/team/leave")
    public String leaveTeam(@RequestParam String stuId,
                            HttpSession session,
                            RedirectAttributes redirectAttrs) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        try {
            teamService.leaveTeam(stuId);
            if (isStudent(session)) {
                Student student = (Student) session.getAttribute("student");
                if (student.getStuId().equals(stuId)) {
                    student.setTeamId(null);
                    student.setIsLeader("0");
                    session.setAttribute("student", student);
                }
            }
            redirectAttrs.addFlashAttribute("success", "🟢 已退出队伍！");
        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", "❌ " + e.getMessage());
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "❌ 退出失败：" + e.getMessage());
        }
        return "redirect:/selection";
    }

    // ================= 选择课题 =================
    @PostMapping("/team/select")
    public String selectProject(@RequestParam int teamId,
                                @RequestParam int projId,
                                HttpSession session,
                                RedirectAttributes redirectAttrs) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        try {
            if (isStudent(session)) {
                Student student = (Student) session.getAttribute("student");
                if (!teamService.isTeamLeader(student.getStuId(), teamId)) {
                    redirectAttrs.addFlashAttribute("error", "❌ 只有组长才能选择课题");
                    return "redirect:/selection";
                }
            }
            if (!projectService.isProjectAvailable(projId)) {
                redirectAttrs.addFlashAttribute("error", "❌ 题目不可选（已被选或未通过审核）");
                return "redirect:/selection";
            }
            teamService.selectProject(teamId, projId);
            projectService.updateProjectStatus(projId, 2);
            redirectAttrs.addFlashAttribute("success", "🎉 课题锁定成功！");
        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", "❌ " + e.getMessage());
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "❌ 选题异常：" + e.getMessage());
        }
        return "redirect:/selection";
    }

    // ================= 考勤签到 =================
    @PostMapping("/attendance/signin")
    public String signIn(@RequestParam String stuId,
                         HttpSession session,
                         RedirectAttributes redirectAttrs) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        try {
            if (!studentService.existsStudent(stuId)) {
                redirectAttrs.addFlashAttribute("error", "学号不存在");
                return "redirect:/attendance";
            }
            attendanceService.studentSignIn(stuId);
            redirectAttrs.addFlashAttribute("success", "🟢 签到成功！本日状态：已签到。");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "🔴 签到失败: " + e.getMessage());
        }
        return "redirect:/attendance";
    }

    // ================= 提交文档（含文件上传） =================
    @PostMapping("/attendance/submit-doc")
    public String submitDoc(@RequestParam String stuId,
                            @RequestParam String devLog,
                            @RequestParam("file") MultipartFile file,
                            HttpSession session,
                            RedirectAttributes redirectAttrs) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        try {
            if (!studentService.existsStudent(stuId)) {
                redirectAttrs.addFlashAttribute("error", "学号不存在");
                return "redirect:/attendance";
            }
            attendanceService.submitProjectDocument(stuId, devLog, file);
            redirectAttrs.addFlashAttribute("success", "🟢 成果文档与日志上传成功！");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "🔴 提交失败: " + e.getMessage());
        }
        return "redirect:/attendance";
    }

    // ================= 文件下载/预览 =================
    @GetMapping("/files/{filename}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(System.getProperty("user.dir"), "uploads", filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                String contentType = Files.probeContentType(filePath);
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }
                if (contentType.equals("text/plain")) {
                    contentType = "text/plain; charset=UTF-8";
                }
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ================= 考勤记录查询 =================
    @GetMapping("/attendance/list")
    public String getAttendanceList(@RequestParam(required = false) String stuId,
                                    Model model,
                                    HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        populateCommonData(model, session);
        try {
            List<AttendanceRecord> records;
            if (stuId != null && !stuId.isEmpty()) {
                records = attendanceService.getAttendanceByStudent(stuId);
            } else {
                records = attendanceService.getAllAttendance();
            }
            model.addAttribute("attendanceRecords", records);
            model.addAttribute("selectedStuId", stuId);
        } catch (Exception e) {
            model.addAttribute("attendanceRecords", new ArrayList<>());
            model.addAttribute("selectedStuId", "");
        }
        model.addAttribute("activePanel", "attendance");
        return "index";
    }

    

    @GetMapping("/attendance")
    public String attendance(Model model, HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        if (isTeacher(session)) {
            return "redirect:/project";
        }
        model.addAttribute("activePanel", "attendance");
        populateCommonData(model, session);
        return "index";
    }

    @GetMapping("/admin")
    public String admin(Model model, HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        model.addAttribute("activePanel", "admin");
        populateCommonData(model, session);
        return "index";
    }

    // ================= 个人信息 =================
    @GetMapping("/profile")
    public String profile(Model model, HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        model.addAttribute("activePanel", "profile");
        populateCommonData(model, session);
        return "index";
    }

    // ================= 更新个人信息 =================
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam(required = false) String stuName,
                                @RequestParam(required = false) String college,
                                @RequestParam(required = false) String major,
                                @RequestParam(required = false) String teaName,
                                @RequestParam(required = false) String title,
                                HttpSession session,
                                RedirectAttributes redirectAttrs) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        try {
            if (isTeacher(session)) {
                Teacher teacher = (Teacher) session.getAttribute("teacher");
                if (teacher != null) {
                    teacherService.updateTeacherInfo(teacher.getTeaId(), teaName, title, college, major);
                    Teacher updatedTeacher = teacherService.getTeacherById(teacher.getTeaId());
                    session.setAttribute("teacher", updatedTeacher);
                }
            } else if (isStudent(session)) {
                Student student = (Student) session.getAttribute("student");
                if (student != null) {
                    studentService.updateStudentInfo(student.getStuId(), stuName, college, major);
                    Student updatedStudent = studentService.getStudentById(student.getStuId());
                    session.setAttribute("student", updatedStudent);
                }
            }
            redirectAttrs.addFlashAttribute("success", "🟢 个人信息更新成功！");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "🔴 更新失败: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/project/submit")
    public String submitProject(@RequestParam String teaId,
                                @RequestParam String projName,
                                @RequestParam String content,
                                @RequestParam(value = "file", required = false) MultipartFile file,
                                HttpSession session,
                                RedirectAttributes redirectAttrs) {
        if (!isTeacher(session)) {
            redirectAttrs.addFlashAttribute("error", "🔴 无权限操作");
            return "redirect:/selection";
        }
        try {
            if (file != null && !file.isEmpty()) {
                if (projectService.createProjectWithFile(projName, content, teaId, file)) {
                    redirectAttrs.addFlashAttribute("success", "🟢 课题申报成功！文件已上传，状态已设置为 1 (通过可选中)。");
                } else {
                    redirectAttrs.addFlashAttribute("error", "🔴 申报失败");
                }
            } else {
                if (projectService.createProject(projName, content, teaId)) {
                    redirectAttrs.addFlashAttribute("success", "🟢 课题申报成功！状态已设置为 1 (通过可选中)。");
                } else {
                    redirectAttrs.addFlashAttribute("error", "🔴 申报失败");
                }
            }
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "🔴 申报失败: " + e.getMessage());
        }
        return "redirect:/project";
    }

    @GetMapping("/project/detail/{projId}")
    public String projectDetail(@PathVariable int projId, Model model, HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        try {
            ProjectTitle project = projectService.getProjectById(projId);
            model.addAttribute("project", project);
            
            if (project != null && project.getTeaId() != null) {
                Teacher teacher = teacherService.getTeacherById(project.getTeaId());
                model.addAttribute("projectTeacher", teacher);
            }
            
            model.addAttribute("isStudent", isStudent(session));
            return "project-detail";
        } catch (Exception e) {
            return "redirect:/selection";
        }
    }

    // ================= 删除课题 =================
    @PostMapping("/project/delete")
    public String deleteProject(@RequestParam int projId,
                                HttpSession session,
                                RedirectAttributes redirectAttrs) {
        if (!isTeacher(session)) {
            redirectAttrs.addFlashAttribute("error", "🔴 无权限操作");
            return "redirect:/selection";
        }
        try {
            ProjectTitle project = projectService.getProjectById(projId);
            if (project == null) {
                redirectAttrs.addFlashAttribute("error", "🔴 课题不存在");
                return "redirect:/project";
            }
            
            Teacher teacher = (Teacher) session.getAttribute("teacher");
            if (!project.getTeaId().equals(teacher.getTeaId())) {
                redirectAttrs.addFlashAttribute("error", "🔴 只能删除自己创建的课题");
                return "redirect:/project";
            }
            
            if (project.getStatus() == 2) {
                redirectAttrs.addFlashAttribute("error", "🔴 该课题已被团队选中，无法删除");
                return "redirect:/project";
            }
            
            if (projectService.deleteProject(projId)) {
                redirectAttrs.addFlashAttribute("success", "🟢 课题删除成功！");
            } else {
                redirectAttrs.addFlashAttribute("error", "🔴 删除失败");
            }
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "🔴 删除失败: " + e.getMessage());
        }
        return "redirect:/project";
    }

    // ================= 公告模块：教师端 =================

    @GetMapping("/announcement/teacher")
    public String teacherAnnouncement(Model model, HttpSession session) {
        if (!isLoggedIn(session) || !isTeacher(session)) {
            return redirectToLogin();
        }
        Teacher teacher = (Teacher) session.getAttribute("teacher");
        model.addAttribute("activePanel", "announcement");
        populateCommonData(model, session);

        try {
            List<Announcement> myAnnouncements = announcementService.getTeacherAnnouncements(teacher.getTeaId());
            model.addAttribute("myAnnouncements", myAnnouncements);
        } catch (Exception e) {
            model.addAttribute("myAnnouncements", new ArrayList<>());
        }

        try {
            List<Team> myTeams = announcementService.getTeacherTeams(teacher.getTeaId());
            model.addAttribute("myTeams", myTeams);
        } catch (Exception e) {
            model.addAttribute("myTeams", new ArrayList<>());
        }

        return "index";
    }

    @PostMapping("/announcement/publish")
    public String publishAnnouncement(@RequestParam String title,
                                      @RequestParam String content,
                                      @RequestParam int targetType,
                                      @RequestParam(required = false) Integer teamId,
                                      @RequestParam(required = false) List<String> selectedStuIds,
                                      HttpSession session,
                                      RedirectAttributes redirectAttrs) {
        if (!isLoggedIn(session) || !isTeacher(session)) {
            return redirectToLogin();
        }
        try {
            Teacher teacher = (Teacher) session.getAttribute("teacher");
            String teaId = teacher.getTeaId();

            if (title == null || title.trim().isEmpty()) {
                redirectAttrs.addFlashAttribute("error", "🔴 公告标题不能为空");
                return "redirect:/announcement/teacher";
            }
            if (content == null || content.trim().isEmpty()) {
                redirectAttrs.addFlashAttribute("error", "🔴 公告内容不能为空");
                return "redirect:/announcement/teacher";
            }

            int annoId;
            switch (targetType) {
                case 1:
                    annoId = announcementService.publishToAllStudents(title, content, teaId);
                    break;
                case 2:
                    annoId = announcementService.publishToMyTeams(title, content, teaId);
                    break;
                case 3:
                    if (teamId == null || selectedStuIds == null || selectedStuIds.isEmpty()) {
                        redirectAttrs.addFlashAttribute("error", "🔴 请选择要发送的学生");
                        return "redirect:/announcement/teacher";
                    }
                    annoId = announcementService.publishToTeamStudents(title, content, teaId, teamId, selectedStuIds);
                    break;
                default:
                    redirectAttrs.addFlashAttribute("error", "🔴 无效的发送范围");
                    return "redirect:/announcement/teacher";
            }

            redirectAttrs.addFlashAttribute("success", "🟢 公告发布成功！");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "🔴 发布失败: " + e.getMessage());
        }
        return "redirect:/announcement/teacher";
    }

    // ================= 公告模块：学生端 =================

    @GetMapping("/announcement/student")
    public String studentAnnouncement(Model model, HttpSession session) {
        if (!isLoggedIn(session) || !isStudent(session)) {
            return redirectToLogin();
        }
        Student student = (Student) session.getAttribute("student");
        model.addAttribute("activePanel", "announcement");
        populateCommonData(model, session);

        try {
            List<Announcement> announcements = announcementService.getStudentAnnouncements(student.getStuId());
            model.addAttribute("studentAnnouncements", announcements);
            int unreadCount = announcementService.getUnreadCount(student.getStuId());
            model.addAttribute("unreadCount", unreadCount);
        } catch (Exception e) {
            model.addAttribute("studentAnnouncements", new ArrayList<>());
            model.addAttribute("unreadCount", 0);
        }

        return "index";
    }

    @GetMapping("/announcement/detail/{annoId}")
    public String announcementDetail(@PathVariable int annoId, Model model, HttpSession session) {
        if (!isLoggedIn(session)) {
            return redirectToLogin();
        }
        try {
            Announcement announcement = announcementService.getAnnouncementById(annoId);
            model.addAttribute("announcement", announcement);

            if (isStudent(session)) {
                Student student = (Student) session.getAttribute("student");
                announcementService.markAsRead(annoId, student.getStuId());
            }

            model.addAttribute("activePanel", "announcement");
            populateCommonData(model, session);
            return "announcement-detail";
        } catch (Exception e) {
            return "redirect:/announcement/student";
        }
    }

    // ================= API：获取团队学生列表 =================
    @GetMapping("/api/team/{teamId}/students")
    @ResponseBody
    public List<Map<String, Object>> getTeamStudentsApi(@PathVariable int teamId, HttpSession session) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (!isLoggedIn(session) || !isTeacher(session)) {
            return result;
        }
        try {
            List<Student> students = studentService.getStudentsByTeamId(teamId);
            for (Student s : students) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("stuId", s.getStuId());
                item.put("stuName", s.getStuName());
                item.put("isLeader", s.getIsLeader());
                result.add(item);
            }
        } catch (Exception ignored) {}
        return result;
    }
}