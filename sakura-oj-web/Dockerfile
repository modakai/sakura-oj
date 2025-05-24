FROM nginx:latest

# 暴露80端口
EXPOSE 80

# 定义数据卷
VOLUME ["/usr/share/nginx/html", "/etc/nginx/nginx.conf"]

# 启动nginx服务
CMD ["nginx", "-g", "daemon off;"]