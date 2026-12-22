local key = KEYS[1]
local expireIn = tonumber(ARGV[1])
local id = ARGV[2]

local exists = redis.call("EXISTS", key)

if exists == 1 then
    local state = redis.call("HGET", key , "state");

    if state == "COMPLETED" then
        local output = redis.call("HGET", key, "result");
        return "1\t" .. output
    end
    return "-1"
else
    redis.call("HSET", key, "state" , "IN_PROGRESS");
    redis.call("HSET", key, "owner", id);
    redis.call("EXPIRE", key , expireIn);
    return "0"
end
