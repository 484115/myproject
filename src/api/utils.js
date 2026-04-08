import request from '@/utils/request'

export function  getWeather(){
    return request({
        url:'/weather',
        method:'get'
        
    })
}