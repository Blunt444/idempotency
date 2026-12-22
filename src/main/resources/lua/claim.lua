local key = KEYS[1]
local expireIn = tonumber(ARGV[1])

local exists = redis.call("EXISTS", key)

if exists == 1 then
    return 1
else
    redis.call("SET", key, "", "EX", expireIn);
    return 0
end
