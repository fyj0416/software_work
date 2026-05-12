package com.lab.equipment.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.lab.equipment.entity.Device;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class ExcelUtil {

    public static <T> void exportExcel(HttpServletResponse response, String fileName, 
                                       Class<T> clazz, List<T> data) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String encodedFileName = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
        
        EasyExcel.write(response.getOutputStream(), clazz).sheet("数据").doWrite(data);
    }

    public static List<Device> importDeviceExcel(MultipartFile file) throws IOException {
        List<Device> devices = new ArrayList<>();
        
        EasyExcel.read(file.getInputStream(), Device.class, new AnalysisEventListener<Device>() {
            @Override
            public void invoke(Device device, AnalysisContext context) {
                devices.add(device);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        }).sheet().doRead();
        
        return devices;
    }
}
