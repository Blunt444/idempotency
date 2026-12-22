local key = KEYS[1]
local expireIn = tonumber(ARGV[1])

local exists = redis.call("EXISTS", key)

if exists == 1 then
    return 1
else
    redis.call("HSET", key, "state" , "IN_PROGRESS");
    redis.call("EXPIRE", key , expireIn);
    return 0
end
